package com.mohamedgomaa.pubghelper;
import android.content.*;import android.content.pm.PackageInstaller;
public class InstallReceiver extends BroadcastReceiver{public void onReceive(Context c,Intent i){int s=i.getIntExtra(PackageInstaller.EXTRA_STATUS,-1);
 if(s==PackageInstaller.STATUS_PENDING_USER_ACTION){Intent confirm=i.getParcelableExtra(Intent.EXTRA_INTENT);confirm.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);c.startActivity(confirm);}}}
