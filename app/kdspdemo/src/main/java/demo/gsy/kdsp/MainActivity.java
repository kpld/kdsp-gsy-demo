package demo.gsy.kdsp;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;

import com.shuyu.gsyvideoplayer.GSYVideoManager;
import com.shuyu.gsyvideoplayer.builder.GSYVideoOptionBuilder;
import com.shuyu.gsyvideoplayer.player.IjkPlayerManager;
import com.shuyu.gsyvideoplayer.player.PlayerFactory;
import com.shuyu.gsyvideoplayer.video.StandardGSYVideoPlayer;

/**
 * Minimal GSYVideoPlayer demo that plays a kdsp:// stream.
 *
 * The heavy lifting is not here: the kdsp URLProtocol lives in the
 * locally rebuilt libijkffmpeg.so (FFmpeg n5.1.10 from CarGuo's fork,
 * with libavformat/kdsp.c added), and the matching ijkplayer-java
 * classes come from a locally built AAR whose default
 * protocol_whitelist includes "kdsp". This activity only wires the
 * GSY UI to the ijk player backend and hands it the URL.
 */
public class MainActivity extends AppCompatActivity {

    private StandardGSYVideoPlayer player;
    private EditText urlInput;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // GSY defaults to the system player in some configs; force ijk,
        // the only backend that knows the kdsp protocol.
        PlayerFactory.setPlayManager(IjkPlayerManager.class);

        player = findViewById(R.id.player);
        urlInput = findViewById(R.id.url_input);
        Button playButton = findViewById(R.id.play_button);
        playButton.setOnClickListener(v -> {
            String url = urlInput.getText().toString().trim();
            if (url.isEmpty())
                return;
            GSYVideoOptionBuilder builder = new GSYVideoOptionBuilder();
            builder.setIsTouchWiget(true)
                    .setUrl(url)
                    .setVideoTitle(url)
                    .setCacheWithPlay(false)
                    .setIsTouchWigetFull(false)
                    .setRotateViewAuto(false)
                    .setLockLand(false)
                    .setShowFullAnimation(false)
                    .setNeedLockFull(true)
                    .build(player);
            player.getBackButton().setVisibility(android.view.View.GONE);
            player.startPlayLogic();
        });
    }

    @Override
    protected void onPause() {
        super.onPause();
        GSYVideoManager.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        GSYVideoManager.onResume();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        GSYVideoManager.releaseAllVideos();
    }

    @Override
    public void onBackPressed() {
        if (!GSYVideoManager.backFromWindowFull(this)) {
            super.onBackPressed();
        }
    }
}
