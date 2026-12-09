package com.bapps.wagroups;

import static org.junit.Assert.assertNotNull;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.view.View;

import androidx.test.core.app.ApplicationProvider;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

import java.io.File;
import java.io.FileOutputStream;

/**
 * Renders the real activities on the JVM (Robolectric, native graphics) and writes PNGs.
 * This is the only way to look at the UI here: the box has no KVM, so no emulator.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, qualifiers = "ar-rEG-w411dp-h891dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class ScreenshotTest {

    private static final int W = 1080;
    private static final int H = 2280;

    private void shoot(Activity a, String name) throws Exception {
        View root = a.getWindow().getDecorView();
        root.measure(View.MeasureSpec.makeMeasureSpec(W, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(H, View.MeasureSpec.EXACTLY));
        root.layout(0, 0, W, H);
        Bitmap bmp = Bitmap.createBitmap(W, H, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bmp);
        root.draw(canvas);
        File dir = new File("/home/sandbox/wk/shots");
        if (!dir.exists()) dir.mkdirs();
        try (FileOutputStream out = new FileOutputStream(new File(dir, name + ".png"))) {
            bmp.compress(Bitmap.CompressFormat.PNG, 100, out);
        }
        assertNotNull(bmp);
    }

    @Test
    public void main() throws Exception {
        ActivityController<MainActivity> c = Robolectric.buildActivity(MainActivity.class).setup();
        shoot(c.get(), "01-main");
    }

    @Test
    public void phone() throws Exception {
        ActivityController<PhoneActivity> c = Robolectric.buildActivity(PhoneActivity.class).setup();
        shoot(c.get(), "02-phone");
    }

    @Test
    public void otp() throws Exception {
        android.content.Intent i = new android.content.Intent(ApplicationProvider.getApplicationContext(), OtpActivity.class);
        i.putExtra("phone", "+201012345678");
        ActivityController<OtpActivity> c = Robolectric.buildActivity(OtpActivity.class, i).setup();
        shoot(c.get(), "03-otp");
    }

    @Test
    public void addGroup() throws Exception {
        ActivityController<AddGroupActivity> c = Robolectric.buildActivity(AddGroupActivity.class).setup();
        shoot(c.get(), "04-add");
    }

    @Test
    public void profile() throws Exception {
        ActivityController<ProfileActivity> c = Robolectric.buildActivity(ProfileActivity.class).setup();
        shoot(c.get(), "05-profile");
    }

    @Test
    public void update() throws Exception {
        android.content.Intent i = new android.content.Intent(ApplicationProvider.getApplicationContext(), UpdateActivity.class);
        i.putExtra(UpdateActivity.EXTRA_VERSION, "1.2.0");
        i.putExtra(UpdateActivity.EXTRA_URL, "https://example.com");
        ActivityController<UpdateActivity> c = Robolectric.buildActivity(UpdateActivity.class, i).setup();
        shoot(c.get(), "06-update");
    }
}
