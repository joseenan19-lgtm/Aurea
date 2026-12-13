
package com.aurea.assistant;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setBackgroundColor(Color.rgb(250, 248, 255));

        TextView logo = new TextView(this);
        logo.setText("AUREA");
        logo.setTextSize(38);
        logo.setTextColor(Color.rgb(112, 65, 180));
        logo.setGravity(Gravity.CENTER);

        TextView status = new TextView(this);
        status.setText("Sua assistente pessoal");
        status.setTextSize(16);
        status.setTextColor(Color.DKGRAY);
        status.setGravity(Gravity.CENTER);

        layout.addView(logo);
        layout.addView(status);

        setContentView(layout);
    }
}
