package com.forte.home;

import android.app.Activity;
import android.content.*;
import android.content.pm.*;
import android.os.Bundle;
import android.view.*;
import android.widget.*;
import java.util.*;

public class Apps extends Activity {
    // System plumbing that shouldn't show up as an "app".
    static final Set<String> HIDE = new HashSet<>(Arrays.asList(
            "com.tw.bootanimation/.BootAnimationActivity", "com.android.settings/.InstallActivity",
            "com.dofun.variety/.online.DomesticOnlineActivity"));

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setBackgroundDrawable(Ui.background());
        final PackageManager pm = getPackageManager();

        final List<ResolveInfo> apps = new ArrayList<>();
        for (ResolveInfo r : pm.queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0)) {
            ComponentName cn = new ComponentName(r.activityInfo.packageName, r.activityInfo.name);
            if (!HIDE.contains(cn.flattenToShortString()) && !getPackageName().equals(cn.getPackageName())) apps.add(r);
        }
        Collections.sort(apps, new ResolveInfo.DisplayNameComparator(pm));

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(24, 20, 24, 0);
        root.addView(Ui.text(this, "Apps", 40, Ui.TEXT, "sans-serif-light"));

        GridView grid = new GridView(this);
        grid.setNumColumns(4);
        grid.setVerticalSpacing(14);
        grid.setHorizontalSpacing(14);
        grid.setPadding(0, 20, 0, 24);
        grid.setClipToPadding(false);
        grid.setSelector(new android.graphics.drawable.ColorDrawable(0));
        grid.setAdapter(new BaseAdapter() {
            public int getCount() { return apps.size(); }
            public Object getItem(int i) { return apps.get(i); }
            public long getItemId(int i) { return i; }
            public View getView(int i, View v, ViewGroup parent) {
                ViewHolder h;
                if (v == null) {
                    LinearLayout cell = new LinearLayout(Apps.this);
                    cell.setOrientation(LinearLayout.VERTICAL);
                    cell.setGravity(Gravity.CENTER);
                    cell.setPadding(6, 18, 6, 14);
                    h = new ViewHolder();
                    h.icon = new ImageView(Apps.this);
                    cell.addView(h.icon, new LinearLayout.LayoutParams(72, 72));
                    h.label = Ui.text(Apps.this, "", 16, Ui.TEXT2, "sans-serif");
                    h.label.setGravity(Gravity.CENTER);
                    h.label.setPadding(0, 10, 0, 0);
                    cell.addView(h.label, new LinearLayout.LayoutParams(-1, -2));
                    cell.setTag(h);
                    v = cell;
                } else h = (ViewHolder) v.getTag();
                ResolveInfo r = apps.get(i);
                h.icon.setImageDrawable(r.loadIcon(pm));
                h.label.setText(r.loadLabel(pm));
                return v;
            }
        });
        grid.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            public void onItemClick(AdapterView<?> p, View v, int i, long id) {
                ActivityInfo a = apps.get(i).activityInfo;
                Ui.launch(Apps.this, new ComponentName(a.packageName, a.name));
            }
        });
        root.addView(grid, new LinearLayout.LayoutParams(-1, 0, 1));
        setContentView(root);
    }

    private static class ViewHolder { ImageView icon; TextView label; }
}
