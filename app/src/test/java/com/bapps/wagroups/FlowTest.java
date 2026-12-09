package com.bapps.wagroups;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.test.core.app.ApplicationProvider;

import com.bapps.wagroups.data.CatalogRepo;
import com.bapps.wagroups.data.Prefs;

import org.json.JSONArray;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;

/**
 * Drives the real screens end to end on the JVM: register a number without OTP,
 * reach the add-group form, submit a group, and route a join through the ad gate.
 * This is the only runtime evidence available here: the box has no KVM, so no emulator.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, qualifiers = "ar-rEG-w411dp-h891dp-xxhdpi")
public class FlowTest {

    private Application app;
    private SharedPreferences sp;

    @Before
    public void setUp() {
        app = ApplicationProvider.getApplicationContext();
        sp = app.getSharedPreferences("wagroups", 0);
    }

    private Prefs prefs(Context c) {
        return CatalogRepo.get(c).prefs();
    }

    private int subs(Context c) {
        try {
            return new JSONArray(prefs(c).mySubmissions()).length();
        } catch (Exception e) {
            return -1;
        }
    }

    @Test
    public void phoneScreenSendsValidNumberToOtp() {
        ActivityController<PhoneActivity> c = Robolectric.buildActivity(PhoneActivity.class).setup();
        PhoneActivity a = c.get();
        ((EditText) a.findViewById(R.id.phone)).setText("01012345678");
        a.findViewById(R.id.btnSend).performClick();
        Intent next = shadowOf(a).getNextStartedActivity();
        assertNotNull("no screen opened after sending the number", next);
        assertEquals(OtpActivity.class.getName(), next.getComponent().getClassName());
        assertEquals("+201012345678", next.getStringExtra("phone"));
    }

    @Test
    public void oneTapNumberSkipsOtpAndOpensForm() {
        ActivityController<PhoneActivity> c = Robolectric.buildActivity(PhoneActivity.class).setup();
        PhoneActivity a = c.get();
        ((EditText) a.findViewById(R.id.phone)).setText("01111111111");
        View skip = a.findViewById(R.id.btnSkipCode);
        assertEquals(View.VISIBLE, skip.getVisibility());
        skip.performClick();
        Intent next = shadowOf(a).getNextStartedActivity();
        assertNotNull("one-tap route opened nothing", next);
        assertEquals(AddGroupActivity.class.getName(), next.getComponent().getClassName());
        assertEquals("+201111111111", prefs(a).phone());
        assertFalse(prefs(a).verified());
    }

    @Test
    public void skipVerificationSavesAccountAndOpensAddGroup() {
        Intent i = new Intent(app, OtpActivity.class).putExtra("phone", "+201012345678");
        ActivityController<OtpActivity> c = Robolectric.buildActivity(OtpActivity.class, i).setup();
        OtpActivity a = c.get();
        TextView btn = a.findViewById(R.id.btnVerify);
        assertEquals("متابعة من غير تحقق", btn.getText().toString());
        btn.performClick();
        Intent next = shadowOf(a).getNextStartedActivity();
        assertNotNull("skip verification opened nothing", next);
        assertEquals(AddGroupActivity.class.getName(), next.getComponent().getClassName());
        assertEquals("+201012345678", prefs(a).phone());
        assertFalse(prefs(a).verified());
    }

    @Test
    public void addGroupFabOpensFormWhenPhoneSaved() {
        prefs(app).setPhone("+201012345678");
        prefs(app).setVerified(false);
        ActivityController<MainActivity> c = Robolectric.buildActivity(MainActivity.class).setup();
        MainActivity a = c.get();
        a.findViewById(R.id.fab).performClick();
        Intent next = shadowOf(a).getNextStartedActivity();
        assertNotNull(next);
        assertEquals(AddGroupActivity.class.getName(), next.getComponent().getClassName());
    }

    @Test
    public void submittingGroupStoresPendingSubmission() {
        prefs(app).setPhone("+201012345678");
        ActivityController<AddGroupActivity> c = Robolectric.buildActivity(AddGroupActivity.class).setup();
        AddGroupActivity a = c.get();
        int before = subs(a);
        ((EditText) a.findViewById(R.id.link)).setText("https://chat.whatsapp.com/AbCdEfGhJkLmNoPqRsTuVw");
        ((EditText) a.findViewById(R.id.name)).setText("جروب تجريبي للاختبار");
        a.findViewById(R.id.btnSubmit).performClick();
        try {
            JSONArray arr = new JSONArray(prefs(a).mySubmissions());
            assertEquals(before + 1, arr.length());
            assertEquals("AbCdEfGhJkLmNoPqRsTuVw", arr.getJSONObject(arr.length() - 1).getString("code"));
        } catch (Exception e) {
            throw new AssertionError("submission was not stored: " + e);
        }
    }

    @Test
    public void formStaysUsableWithoutANumber() {
        prefs(app).setPhone("");
        ActivityController<AddGroupActivity> c = Robolectric.buildActivity(AddGroupActivity.class).setup();
        AddGroupActivity a = c.get();
        int before = subs(a);
        assertEquals(View.VISIBLE, a.findViewById(R.id.accountNote).getVisibility());
        ((EditText) a.findViewById(R.id.link)).setText("https://chat.whatsapp.com/ZzYyXxWwVvUuTtSsRrQqPp");
        ((EditText) a.findViewById(R.id.name)).setText("جروب من غير رقم");
        a.findViewById(R.id.btnSubmit).performClick();
        try {
            JSONArray arr = new JSONArray(prefs(a).mySubmissions());
            assertEquals(before + 1, arr.length());
        } catch (Exception e) {
            throw new AssertionError("submission without a number failed: " + e);
        }
    }

    @Test
    public void groupJoinButtonGoesThroughAdGate() {
        Intent gi = new Intent(app, GroupActivity.class).putExtra("code", "E5khdMm7A9nLWyJfHFAJJD");
        ActivityController<GroupActivity> gc = Robolectric.buildActivity(GroupActivity.class, gi).setup();
        GroupActivity a = gc.get();
        a.findViewById(R.id.btnJoin).performClick();
        Intent next = shadowOf(a).getNextStartedActivity();
        assertNotNull("join opened nothing", next);
        assertEquals(AdGateActivity.class.getName(), next.getComponent().getClassName());
        assertTrue(next.getStringExtra("url").startsWith("https://chat.whatsapp.com/"));
    }

    @Test
    public void adGateSkipOpensTheGroupLink() {
        Intent i = new Intent(app, AdGateActivity.class)
                .putExtra("url", "https://chat.whatsapp.com/AbCdEfGhJkLmNoPqRsTuVw");
        ActivityController<AdGateActivity> c = Robolectric.buildActivity(AdGateActivity.class, i).setup();
        AdGateActivity a = c.get();
        a.findViewById(R.id.btnSkip).performClick();
        Intent next = shadowOf(a).getNextStartedActivity();
        assertNotNull("ad gate did not open the link", next);
        assertEquals(Intent.ACTION_VIEW, next.getAction());
        assertEquals(Uri.parse("https://chat.whatsapp.com/AbCdEfGhJkLmNoPqRsTuVw"), next.getData());
    }

    @Test
    public void adGateOpensTheLinkWhenNoAdIsReady() {
        Intent i = new Intent(app, AdGateActivity.class)
                .putExtra("url", "https://chat.whatsapp.com/QqWwEeRrTtYyUuIiOoPpAa");
        ActivityController<AdGateActivity> c = Robolectric.buildActivity(AdGateActivity.class, i).setup();
        AdGateActivity a = c.get();
        // No ad can load here, so the gate must give up after its wait and open the group.
        org.robolectric.shadows.ShadowLooper.idleMainLooper(5, java.util.concurrent.TimeUnit.SECONDS);
        Intent next = shadowOf(a).getNextStartedActivity();
        assertNotNull("gate never opened the link when no ad was ready", next);
        assertEquals(Intent.ACTION_VIEW, next.getAction());
        assertEquals(Uri.parse("https://chat.whatsapp.com/QqWwEeRrTtYyUuIiOoPpAa"), next.getData());
    }
}
