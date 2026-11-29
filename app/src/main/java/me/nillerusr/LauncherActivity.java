package me.nillerusr;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.Switch;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.text.util.Linkify;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import com.valvesoftware.source.R;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import org.libsdl.app.SDLActivity;

/* loaded from: classes.dex */
public class LauncherActivity extends Activity {
    static EditText EnvEdit = null;
    public static String PKG_NAME = null;
    static final int REQUEST_PERMISSIONS = 42;
    static CheckBox check_updates;
    static EditText cmdArgs;
    static EditText res_height;
    static EditText res_width;
    static CheckBox useVolumeButtons;
    public SharedPreferences mPref;

    // Launcher toggles -> engine command line flags
    static final String OPT_MERGED = "opt_merged";
    static final String OPT_GAMEPADUI = "opt_gamepadui";
    static final String OPT_MANGOHUD = "opt_mangohud";
    static final String[] MANAGED_FLAGS = { "-nomerged", "-gamepadui", "-nogamepadui", "-mangohud" };
    public static boolean can_write = true;
    static EditText GamePath = null;
    public static final int sdk = Integer.valueOf(Build.VERSION.SDK).intValue();

    public void applyPermissions(String[] permissions, int code) {
        List<String> requestPermissions = new ArrayList<>();
        for (int i = 0; i < permissions.length; i++) {
            if (checkSelfPermission(permissions[i]) != 0) {
                requestPermissions.add(permissions[i]);
            }
        }
        if (!requestPermissions.isEmpty()) {
            String[] requestPermissionsArray = new String[requestPermissions.size()];
            for (int i2 = 0; i2 < requestPermissions.size(); i2++) {
                requestPermissionsArray[i2] = requestPermissions.get(i2);
            }
            requestPermissions(requestPermissionsArray, code);
        }
    }

    @Override // android.app.Activity
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        if (requestCode == REQUEST_PERMISSIONS && grantResults[0] == -1) {
            Toast.makeText(this, R.string.srceng_launcher_error_no_permission, 1).show();
            finish();
        }
    }

    public static String getDefaultDir() {
        File dir = Environment.getExternalStorageDirectory();
        return (dir == null || !dir.exists()) ? "/sdcard/" : dir.getPath();
    }

    public static String getAndroidDataDir() {
        String path = getDefaultDir() + "/Android/data/" + PKG_NAME + "/files";
        File directory = new File(path);
        if (!directory.exists()) {
            directory.mkdirs();
        }
        return path;
    }

    public static void changeButtonsStyle(ViewGroup parent) {
        if (sdk < 21) {
            for (int i = parent.getChildCount() - 1; i >= 0; i--) {
                try {
                    View child = parent.getChildAt(i);
                    if (child != null) {
                        if (child instanceof ViewGroup) {
                            changeButtonsStyle((ViewGroup) child);
                        } else if (child instanceof Button) {
                            Button b = (Button) child;
                            Drawable bg = b.getBackground();
                            if (bg != null) {
                                bg.setAlpha(96);
                            }
                            b.setTextColor(-1);
                            b.setTextSize(15.0f);
                            b.setTypeface(b.getTypeface(), 1);
                        } else if (child instanceof EditText) {
                            EditText b2 = (EditText) child;
                            b2.setBackgroundColor(-14211289);
                            b2.setTextColor(-1);
                            b2.setTextSize(15.0f);
                        }
                    }
                } catch (Exception e) {
                }
            }
        }
    }

    @Override // android.app.Activity
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        PKG_NAME = getApplication().getPackageName();
        requestWindowFeature(1);
        if (sdk >= 21) {
            super.setTheme(android.R.style.Theme_Material);
        } else {
            super.setTheme(android.R.style.Theme);
        }
        this.mPref = getSharedPreferences("mod", 0);
        setContentView(R.layout.activity_launcher);
        cmdArgs = (EditText) findViewById(R.id.edit_cmdline);
        EnvEdit = (EditText) findViewById(R.id.edit_env);
        GamePath = (EditText) findViewById(R.id.edit_gamepath);
        Button button = (Button) findViewById(R.id.button_launch);
        button.setOnClickListener(new View.OnClickListener() { // from class: me.nillerusr.LauncherActivity.1
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                LauncherActivity.this.startSource(v);
            }
        });
        Button aboutButton = (Button) findViewById(R.id.button_about);
        aboutButton.setOnClickListener(new View.OnClickListener() { // from class: me.nillerusr.LauncherActivity.2
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                int pad = (int) (18 * getResources().getDisplayMetrics().density);
                ScrollView scroll = new ScrollView(LauncherActivity.this);
                scroll.setPadding(pad, pad, pad, pad);
                TextView text = new TextView(LauncherActivity.this);
                text.setText(R.string.srceng_launcher_about_text);
                text.setTextSize(15.0f);
                text.setLinkTextColor(getResources().getColor(R.color.hl_color));
                text.setTextIsSelectable(true);
                Linkify.addLinks(text, Linkify.WEB_URLS);
                scroll.addView(text);
                new AlertDialog.Builder(LauncherActivity.this, android.R.style.Theme_Material_Dialog_Alert)
                    .setTitle(R.string.srceng_launcher_about)
                    .setView(scroll)
                    .setPositiveButton(R.string.srceng_launcher_ok, null)
                    .show();
            }
        });
        Button dirButton = (Button) findViewById(R.id.button_gamedir);
        dirButton.setOnClickListener(new View.OnClickListener() { // from class: me.nillerusr.LauncherActivity.3
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                Intent intent = new Intent(LauncherActivity.this, (Class<?>) DirchActivity.class);
                intent.addFlags(268435456);
                LauncherActivity.this.startActivity(intent);
            }
        });
        getResources().getString(R.string.last_commit);
        String savedArgv = this.mPref.getString("argv", getString(R.string.default_commandline_arguments));
        // First run with toggles: take the initial state from flags already in the command line
        if (!this.mPref.contains(OPT_MANGOHUD)) {
            SharedPreferences.Editor e = this.mPref.edit();
            e.putBoolean(OPT_MANGOHUD, hasFlag(savedArgv, "-mangohud"));
            e.putBoolean(OPT_GAMEPADUI, hasFlag(savedArgv, "-gamepadui"));
            e.putBoolean(OPT_MERGED, !hasFlag(savedArgv, "-nomerged"));
            e.commit();
        }
        cmdArgs.setText(stripManagedFlags(savedArgv));
        LinearLayout features = (LinearLayout) findViewById(R.id.features_container);
        if (getResources().getBoolean(R.bool.show_merged_toggle)) {
            addToggle(features, R.string.opt_merged_title, R.string.opt_merged_info, OPT_MERGED, true, true);
        }
        addToggle(features, R.string.opt_gamepadui_title, R.string.opt_gamepadui_info, OPT_GAMEPADUI, false, true);
        addToggle(features, R.string.opt_mangohud_title, R.string.opt_mangohud_info, OPT_MANGOHUD, false, false);
        GamePath.setText(this.mPref.getString("gamepath", getDefaultDir() + "/srceng"));
        EnvEdit.setText(this.mPref.getString("env", getString(R.string.default_env)));
        changeButtonsStyle((ViewGroup) getWindow().getDecorView());
        if (sdk >= 23) {
            applyPermissions(new String[]{"android.permission.WRITE_EXTERNAL_STORAGE", "android.permission.RECORD_AUDIO"}, REQUEST_PERMISSIONS);
        }
    }

    static boolean hasFlag(String argv, String flag) {
        for (String t : argv.trim().split("\\s+")) {
            if (t.equals(flag)) {
                return true;
            }
        }
        return false;
    }

    static String stripManagedFlags(String argv) {
        StringBuilder sb = new StringBuilder();
        for (String t : argv.trim().split("\\s+")) {
            if (t.isEmpty()) {
                continue;
            }
            boolean managed = false;
            for (String f : MANAGED_FLAGS) {
                if (t.equals(f)) {
                    managed = true;
                }
            }
            if (!managed) {
                if (sb.length() > 0) {
                    sb.append(' ');
                }
                sb.append(t);
            }
        }
        return sb.toString();
    }

    // Final command line: what the user typed + the flags of the toggles
    String buildArgv() {
        String argv = stripManagedFlags(cmdArgs.getText().toString());
        if (getResources().getBoolean(R.bool.show_merged_toggle) && !this.mPref.getBoolean(OPT_MERGED, true)) {
            argv += " -nomerged";
        }
        argv += this.mPref.getBoolean(OPT_GAMEPADUI, false) ? " -gamepadui" : " -nogamepadui";
        if (this.mPref.getBoolean(OPT_MANGOHUD, false)) {
            argv += " -mangohud";
        }
        return argv.trim();
    }

    // One toggle row: title, round "i" button that explains it, switch
    void addToggle(LinearLayout parent, int titleRes, final int infoRes, final String key, boolean def, boolean divider) {
        float d = getResources().getDisplayMetrics().density;
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding((int) (14 * d), (int) (10 * d), (int) (14 * d), (int) (10 * d));

        final int titleResF = titleRes;
        TextView title = new TextView(this);
        title.setText(titleRes);
        title.setTextColor(Color.WHITE);
        title.setTextSize(16.0f);
        row.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));

        TextView info = new TextView(this);
        info.setText("i");
        info.setTextColor(getResources().getColor(R.color.hl_color));
        info.setTextSize(14.0f);
        info.setTypeface(info.getTypeface(), 3);
        info.setGravity(Gravity.CENTER);
        info.setBackgroundResource(R.drawable.info_circle);
        LinearLayout.LayoutParams ip = new LinearLayout.LayoutParams((int) (26 * d), (int) (26 * d));
        ip.rightMargin = (int) (14 * d);
        info.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                new AlertDialog.Builder(LauncherActivity.this, android.R.style.Theme_Material_Dialog_Alert)
                    .setTitle(titleResF)
                    .setMessage(infoRes)
                    .setPositiveButton(R.string.info_close, null)
                    .show();
            }
        });
        row.addView(info, ip);

        Switch sw = new Switch(this);
        sw.setChecked(this.mPref.getBoolean(key, def));
        int accent = getResources().getColor(R.color.hl_color);
        int[][] states = new int[][] { new int[] { android.R.attr.state_checked }, new int[0] };
        sw.setThumbTintList(new ColorStateList(states, new int[] { accent, 0xFFBBBBBB }));
        sw.setTrackTintList(new ColorStateList(states, new int[] { (accent & 0x00FFFFFF) | 0x66000000, 0x66888888 }));
        final String keyF = key;
        sw.setOnCheckedChangeListener(new android.widget.CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(android.widget.CompoundButton b, boolean checked) {
                LauncherActivity.this.mPref.edit().putBoolean(keyF, checked).commit();
            }
        });
        row.addView(sw);
        parent.addView(row);

        if (divider) {
            View line = new View(this);
            line.setBackgroundColor(0xFF3A3A3A);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 1);
            lp.leftMargin = (int) (14 * d);
            lp.rightMargin = (int) (14 * d);
            parent.addView(line, lp);
        }
    }

    public void saveSettings(SharedPreferences.Editor editor) {
        String argv = buildArgv();
        String gamepath = GamePath.getText().toString();
        String env = EnvEdit.getText().toString();
        editor.putString("argv", argv);
        editor.putString("gamepath", gamepath);
        editor.putString("env", env);
        editor.commit();
    }

    public void startSource(View view) {
        GamePath.getText().toString();
        SharedPreferences.Editor editor = this.mPref.edit();
        saveSettings(editor);
        if (sdk >= 19) {
            editor.putBoolean("immersive_mode", true);
        } else {
            editor.putBoolean("immersive_mode", false);
        }
        editor.commit();
        Intent intent = new Intent(this, (Class<?>) SDLActivity.class);
        intent.addFlags(268435456);
        startActivity(intent);
    }

    @Override // android.app.Activity
    public void onPause() {
        Log.v("SRCAPK", "onPause");
        saveSettings(this.mPref.edit());
        super.onPause();
    }
}
