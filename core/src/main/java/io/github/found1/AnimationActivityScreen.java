package io.github.found1;

// ============================================================
// 🎮 ANIMATION ACTIVITY — BUILD YOUR OWN ANIMATION SCREEN
// ============================================================
//
// Activity — L07 · Apr 15, 2026 · 15 pts
//
// SCENARIO:
//   You have the same three sprite sheets from the demo, but the Screen
//   is empty. Build it from scratch, section by section.
//
// REQUIREMENTS:
//   1. Place player.png, enemy-slime.png, coin.png in your assets/ folder
//   2. In your Main.java, set this screen: setScreen(new AnimationActivityScreen());
//   3. Complete every TODO — run frequently to catch errors early
//
// CHECKLIST (what "done" looks like):
//   ☐ Player appears and cycles through idle animation when no keys pressed
//   ☐ Pressing LEFT/RIGHT runs the player with run animation
//   ☐ Sprite flips to face the direction of movement
//   ☐ Pressing SPACE plays jump animation ONCE (doesn't loop)
//   ☐ Pressing DOWN plays a crouch animation (NEW — not in demo!)
//   ☐ Slime enemy bounces on the right side
//   ☐ A row of 4 spinning coins appears above
//   ☐ No sprite sheets stay loaded after the screen closes (dispose!)
//
// ============================================================

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

public class AnimationActivityScreen implements Screen {

    // ══════════════════════════════════════════
    // SECTION 1: State Tracking (2 pts)
    // ══════════════════════════════════════════

    // TODO 1a: Create an enum called PlayerState with FOUR values:
    //   IDLE, RUNNING, JUMPING, CROUCHING
    //   (The demo only had 3 — you're adding CROUCHING!)
    enum PlayerState {
        IDLE,
        RUNNING,
        JUMPING,
        CROUCHING
    }


    // TODO 1b: Declare these fields (initialize where indicated):
    //   - SpriteBatch called batch
    private SpriteBatch batch;
    private OrthographicCamera camera;
    private Texture playerSheet, enemySheet, coinSheet;
    private Animation<TextureRegion> idleAnim, runAnim, jumpAnim, crouchAnim;
    private Animation<TextureRegion> slimeAnim, coinAnim;
    private float stateTime = 0f;
    private PlayerState state = PlayerState.IDLE;
    private boolean facingRight = true;
    private float playerX = 100f, playerY = 100f;


    // ══════════════════════════════════════════
    // SECTION 2: Loading Assets in show() (4 pts)
    // ══════════════════════════════════════════

    @Override
    public void show() {

        batch = new SpriteBatch();
        camera = new OrthographicCamera();
        camera.setToOrtho(false, 640, 480);

        playerSheet = new Texture("player.png");

        TextureRegion[][] pGrid = TextureRegion.split(playerSheet, 64, 64);

        idleAnim = new Animation<>(0.2f, pGrid[0]);
        runAnim = new Animation<>(0.1f, pGrid[1]);
        jumpAnim = new Animation<>(0.15f, pGrid[0]);
        crouchAnim = new Animation<>(0.5f, pGrid[0]);

        idleAnim.setPlayMode(Animation.PlayMode.LOOP);
        runAnim.setPlayMode(Animation.PlayMode.LOOP);
        jumpAnim.setPlayMode(Animation.PlayMode.NORMAL);
        crouchAnim.setPlayMode(Animation.PlayMode.LOOP);

        enemySheet = new Texture(("enemy-slime.png"));
        TextureRegion[][] eGrid = TextureRegion.split(enemySheet, 64, 64);
        slimeAnim = new Animation<>(0.15f, eGrid[0]);
        slimeAnim.setPlayMode(Animation.PlayMode.LOOP);

        coinSheet = new Texture(("coin.png"));
        TextureRegion[][] cGrid = TextureRegion.split(coinSheet, 32, 32);
        coinAnim = new Animation<>(0.08f, cGrid[0]);
        coinAnim.setPlayMode(Animation.PlayMode.LOOP);
    }


    // ══════════════════════════════════════════
    // SECTION 3: Input & State Updates (3 pts)
    // ══════════════════════════════════════════

    @Override
    public void render(float delta) {
        stateTime += delta;

        var previous = state;

        if(Gdx.input.isKeyPressed(Input.Keys.SPACE)) {
            state = PlayerState.JUMPING;
        } else if (Gdx.input.isKeyPressed(Input.Keys.DOWN)) {
            state = PlayerState.CROUCHING;
        } else if (Gdx.input.isKeyPressed(Input.Keys.LEFT)) {
            state = PlayerState.RUNNING;
            facingRight = false;
            playerX -= 100 * delta;
        } else if (Gdx.input.isKeyPressed(Input.Keys.RIGHT)) {
            state = PlayerState.RUNNING;
            facingRight = true;
            playerX += 100 * delta;
        } else {
            state = PlayerState.IDLE;
        }

        if (previous != state) {
            stateTime = 0f;
        }

        // ══════════════════════════════════════════
        // SECTION 4: Picking the Right Animation (3 pts)
        // ══════════════════════════════════════════

        Animation<TextureRegion> current;
        current = switch (state) {
            case IDLE -> idleAnim;
            case RUNNING -> runAnim;
            case JUMPING -> jumpAnim;
            case CROUCHING -> crouchAnim;
            default -> idleAnim;
        };


        boolean looping = state != PlayerState.JUMPING;

        TextureRegion playerFrame = current.getKeyFrame(stateTime, looping);

        if (!facingRight && !playerFrame.isFlipX()){
            playerFrame.flip(true, false);
        }

        if (facingRight && playerFrame.isFlipX()){
            playerFrame.flip(true, false);
        }

        TextureRegion slimeFrame = slimeAnim.getKeyFrame(stateTime, true);
        TextureRegion coinFrame = coinAnim.getKeyFrame(stateTime, true);

        // ══════════════════════════════════════════
        // SECTION 5: Drawing (2 pts)
        // ══════════════════════════════════════════



        Gdx.gl.glClearColor(0.1f, 0.1f, 0.15f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        batch.setProjectionMatrix(camera.combined);

        batch.draw(playerFrame, playerX, playerY);
        batch.draw(slimeFrame, 400f, 100f);
        batch.draw(coinFrame, 260f, 250f);
        batch.draw(coinFrame, 340f, 340f);
        batch.draw(coinFrame, 340f, 250f);
        batch.draw(coinFrame, 380f, 250f);




    }


    // ══════════════════════════════════════════
    // SECTION 6: Cleanup (1 pt)
    // ══════════════════════════════════════════

    @Override
    public void resize(int width, int height) {
        // Already done for you — this keeps the camera matching the window size
        camera.setToOrtho(false, width, height);
    }

    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}

    @Override
    public void dispose() {
        // TODO 6: Dispose of batch and all three sheets to prevent memory leaks
        //   - batch.dispose()
        //   - playerSheet.dispose()
        //   - enemySheet.dispose()
        //   - coinSheet.dispose()


    }
}
