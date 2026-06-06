package com.jlxc.carhudsender;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.media.projection.MediaProjectionManager;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.ScrollView;

public class MainActivity extends Activity {
    private static final int REQ_CAPTURE = 1001;
    private EditText ipEdit, portEdit, xEdit, yEdit, wEdit, hEdit, intervalEdit, qualityEdit;
    private SharedPreferences sp;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        sp = getSharedPreferences("settings", MODE_PRIVATE);
        buildUi();
    }

    private void buildUi() {
        ScrollView scrollView = new ScrollView(this);
        scrollView.setFillViewport(false);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(22), dp(18), dp(22), dp(26));
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        scrollView.addView(root, new ScrollView.LayoutParams(
                ScrollView.LayoutParams.MATCH_PARENT,
                ScrollView.LayoutParams.WRAP_CONTENT
        ));

        TextView title = new TextView(this);
        title.setText("Car HUD Sender\n车机端截图发送器");
        title.setTextSize(24);
        title.setGravity(Gravity.CENTER);
        root.addView(title, new LinearLayout.LayoutParams(-1, -2));

        TextView tip = new TextView(this);
        tip.setText("步骤：填红米 3S 的 IP → 开始发送 → 授权录屏 → 切回高德导航。\n第一版建议：1秒1帧，JPG质量70。裁切区域可后续微调。");
        tip.setTextSize(14);
        tip.setPadding(0, dp(10), 0, dp(10));
        root.addView(tip, new LinearLayout.LayoutParams(-1, -2));

        ipEdit = addField(root, "红米 3S IP", sp.getString("ip", "192.168.1.36"), InputType.TYPE_CLASS_TEXT);
        portEdit = addField(root, "端口", sp.getString("port", "45678"), InputType.TYPE_CLASS_NUMBER);
        xEdit = addField(root, "裁切 X", sp.getString("x", "150"), InputType.TYPE_CLASS_NUMBER);
        yEdit = addField(root, "裁切 Y", sp.getString("y", "45"), InputType.TYPE_CLASS_NUMBER);
        wEdit = addField(root, "裁切宽度", sp.getString("w", "760"), InputType.TYPE_CLASS_NUMBER);
        hEdit = addField(root, "裁切高度", sp.getString("h", "270"), InputType.TYPE_CLASS_NUMBER);
        intervalEdit = addField(root, "发送间隔毫秒", sp.getString("interval", "1000"), InputType.TYPE_CLASS_NUMBER);
        qualityEdit = addField(root, "JPG质量 1-100", sp.getString("quality", "70"), InputType.TYPE_CLASS_NUMBER);

        Button start = new Button(this);
        start.setText("开始发送 / 请求屏幕捕获权限");
        start.setOnClickListener(v -> startCaptureFlow());
        root.addView(start, new LinearLayout.LayoutParams(-1, dp(56)));

        Button stop = new Button(this);
        stop.setText("停止发送");
        stop.setOnClickListener(v -> {
            stopService(new Intent(this, CaptureService.class));
            Toast.makeText(this, "已发送停止命令", Toast.LENGTH_SHORT).show();
        });
        root.addView(stop, new LinearLayout.LayoutParams(-1, dp(56)));

        setContentView(scrollView);
    }

    private EditText addField(LinearLayout root, String label, String value, int inputType) {
        TextView tv = new TextView(this);
        tv.setText(label);
        tv.setTextSize(14);
        tv.setPadding(0, dp(8), 0, 0);
        root.addView(tv, new LinearLayout.LayoutParams(-1, -2));

        EditText et = new EditText(this);
        et.setText(value);
        et.setSingleLine(true);
        et.setInputType(inputType);
        root.addView(et, new LinearLayout.LayoutParams(-1, dp(46)));
        return et;
    }

    private void startCaptureFlow() {
        saveSettings();
        MediaProjectionManager mpm = (MediaProjectionManager) getSystemService(Context.MEDIA_PROJECTION_SERVICE);
        startActivityForResult(mpm.createScreenCaptureIntent(), REQ_CAPTURE);
    }

    private void saveSettings() {
        sp.edit()
                .putString("ip", ipEdit.getText().toString().trim())
                .putString("port", portEdit.getText().toString().trim())
                .putString("x", xEdit.getText().toString().trim())
                .putString("y", yEdit.getText().toString().trim())
                .putString("w", wEdit.getText().toString().trim())
                .putString("h", hEdit.getText().toString().trim())
                .putString("interval", intervalEdit.getText().toString().trim())
                .putString("quality", qualityEdit.getText().toString().trim())
                .apply();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_CAPTURE && resultCode == RESULT_OK && data != null) {
            Intent svc = new Intent(this, CaptureService.class);
            svc.putExtra("resultCode", resultCode);
            svc.putExtra("data", data);
            svc.putExtra("ip", ipEdit.getText().toString().trim());
            svc.putExtra("port", parseInt(portEdit, 45678));
            svc.putExtra("cropX", parseInt(xEdit, 150));
            svc.putExtra("cropY", parseInt(yEdit, 45));
            svc.putExtra("cropW", parseInt(wEdit, 760));
            svc.putExtra("cropH", parseInt(hEdit, 270));
            svc.putExtra("interval", parseInt(intervalEdit, 1000));
            svc.putExtra("quality", parseInt(qualityEdit, 70));
            startService(svc);
            Toast.makeText(this, "已开始发送。现在可以切回高德地图。", Toast.LENGTH_LONG).show();
        } else {
            Toast.makeText(this, "没有授权屏幕捕获", Toast.LENGTH_SHORT).show();
        }
    }

    private int parseInt(EditText et, int def) {
        try { return Integer.parseInt(et.getText().toString().trim()); } catch (Exception e) { return def; }
    }

    private int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density + 0.5f); }
}
