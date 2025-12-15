package com.adobe.marketing.mobile.cordova;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.media.RingtoneManager;
import android.net.Uri;
import androidx.core.app.NotificationCompat;
import android.util.Log;

import java.io.InputStream;
import java.net.URL;
import java.util.Map;
import java.util.HashMap;
import android.os.Build;

import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

public class ACPCore_FirebaseMessagingService extends FirebaseMessagingService  {


    private static final String TAG = "ACPCore_FirebaseMessagingService";//ACPCore_Cordova";

    // ===============================================================
    // Push Notification Methods
    // ===============================================================
    // [START receive_message]
    @Override
    public void onMessageReceived(RemoteMessage remoteMessage) {
        Log.d(TAG, "==> ACPCore_Cordova onMessageReceived");

        try {


            if (remoteMessage.getNotification() != null) {
                Log.d(TAG, "\tNotification Title: " + remoteMessage.getNotification().getTitle());
                Log.d(TAG, "\tNotification Message: " + remoteMessage.getNotification().getBody());
            }

            Intent intent = new Intent(this, ACPCore_Activity.class);

            Map<String, Object> data = new HashMap<String, Object>();
            data.put("wasTapped", false);
            for (String key : remoteMessage.getData().keySet()) {
                Object value = remoteMessage.getData().get(key);
                Log.d(TAG, "\tKey: " + key + " Value: " + value);
                data.put(key, value);
                intent.putExtra(key, (String) value);
            }
            // Only proceed to render a push if it is from Adobe Campaign.
            if (!data.containsKey("_mId")) {
                return;
            }
            intent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);

            // Create the PendingIntent
            PendingIntent pendingIntent = null;
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
                pendingIntent = PendingIntent.getActivity
                        (this, 0, intent, PendingIntent.FLAG_MUTABLE);
            }
            else
            {
                pendingIntent = PendingIntent.getActivity
                        (this, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT);//PendingIntent.FLAG_ONE_SHOT | PendingIntent.FLAG_IMMUTABLE);
            }

            Bitmap remote_picture = null;

            NotificationCompat.Style notificationStyle =  null;
            if (data.containsKey("media-attachment-url")) {
                remote_picture = BitmapFactory.decodeStream((InputStream) new URL(remoteMessage.getData().get("media-attachment-url")).getContent());
                notificationStyle = new NotificationCompat.BigPictureStyle().bigPicture(remote_picture).setSummaryText(remoteMessage.getData().get("body"));
            }
            else
            {
                notificationStyle = new NotificationCompat.BigTextStyle().bigText(remoteMessage.getData().get("body"));
            }

            // Create the push payload
            String channelId = "0";
            Uri defaultSoundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
            NotificationCompat.Builder notificationBuilder =
                    new NotificationCompat.Builder(this, channelId)
                            .setSmallIcon(12345)
                            .setStyle(notificationStyle)
                            .setContentTitle(remoteMessage.getData().get("title"))
                            .setContentText(remoteMessage.getData().get("body"))
                            .setAutoCancel(true)
                            .setSound(defaultSoundUri)

                            .setContentIntent(pendingIntent);

            NotificationManager notificationManager =
                    (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);

            // Since android Oreo notification channel is needed.
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                NotificationChannel channel = new NotificationChannel(channelId,
                        "Miscellaneous",
                        NotificationManager.IMPORTANCE_DEFAULT);
                notificationManager.createNotificationChannel(channel);
            }
            notificationManager.notify(0, notificationBuilder.build());


            ACPCore_Cordova.sendPushPayload(data);

            // [END receive_message]

        } catch (Exception ex) {
            Log.d(TAG, ex.toString());
        }
    }

}
