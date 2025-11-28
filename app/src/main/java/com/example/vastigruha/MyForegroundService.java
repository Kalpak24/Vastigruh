package com.example.vastigruha;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.IBinder;
import android.util.Log;

import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class MyForegroundService extends Service {
    Integer notificationId;

    DatabaseReference rootRef = FirebaseDatabase.getInstance().getReference();
    DatabaseReference notificationRef = rootRef.child("/vasti/notification");
    DatabaseReference lastUserRef = rootRef.child("/LastUser");
    DatabaseReference relayStatusRef = rootRef.child("/RelayStatus");
    DatabaseReference fireDetectionRef1 = rootRef.child("/fireDetection/Sensor_1");
    DatabaseReference fireDetectionRef2 = rootRef.child("/fireDetection/Sensor_2");
    DatabaseReference fireDetectionRef3 = rootRef.child("/fireDetection/Sensor_3");
    DatabaseReference fireDetectionRef4 = rootRef.child("/fireDetection/Sensor_4");
    DatabaseReference fireDetectionRef5 = rootRef.child("/fireDetection/Sensor_5");
    DatabaseReference fireDetectionRef6 = rootRef.child("/fireDetection/Sensor_6");
    String lastNotifiedValue, currentValue;// To store the last notified value
    String lastUserC, relayStatus, lastRelayStatus;
    String lastUserL = "";
    String fLast1 = null, fLast2 = null, fLast3 = null, fLast4 = null, fLast5 = null, fLast6 = null;
    private static final String CHANNEL_ID = "ForegroundServiceChannel";

    @Override
    public void onCreate() {
        super.onCreate();
        createNotificationChannel();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        // Create a notification for the foreground service
        Notification notification = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle("")
                .setContentText("")
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .build();

        // Start the service in the foreground
        startForeground(1, notification);

        // Add your background task here (e.g., checking for database updates)
        performBackgroundTask();

        return START_STICKY;
    }

    private void performBackgroundTask() {
        new Thread(() -> {
            while (true) {
                try {
                    Thread.sleep(5000); // 5-second interval
                    // Replace with your actual task
                    System.out.println("Background task is running...");
                    readDataFromFirebase();
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        }).start();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        System.out.println("Foreground service destroyed");
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel serviceChannel = new NotificationChannel(
                    CHANNEL_ID,
                    "Foreground Service Channel",
                    NotificationManager.IMPORTANCE_DEFAULT
            );
            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(serviceChannel);
            }
        }
    }

    private void readDataFromFirebase() {
        notificationRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                // Get the value of the data
                currentValue = dataSnapshot.getValue(String.class);

                if (currentValue == null) return;

                if (!currentValue.equals(lastNotifiedValue)) {
                    // Only send a notification if the value has changed
//                    Toast.makeText(MyForegroundService.this, currentValue, Toast.LENGTH_SHORT).show();
                    if (currentValue.equals("Accepted")) {
                        sendNotification("VastiGruha", "Check Leave Updates",2);
                    } else if (currentValue.equals("Rejected")) {
                        sendNotification("VastiGruha", "Check Leave Updates",2);
                    }

                    // Update the last notified value
                    lastNotifiedValue = currentValue;

                    notificationRef.setValue("null");
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                // Failed to read value
                Log.w("TAG", "Failed to read value.", error.toException());
            }
        });

        fireDetectionRef1.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {

                // Get the value of the data
                   String fireDetection = dataSnapshot.getValue(String.class);

//                assert fireDetection != null;
                if (fireDetection == null) return;

                if (!fireDetection.equals(fLast1)) {
                    // Only send a notification if the value has changed
//                    Toast.makeText(MyForegroundService.this, ""+fireDetection, Toast.LENGTH_SHORT).show();
                    if (fireDetection.equals("Fire detected")) {
//                        Toast.makeText(MyForegroundService.this, "IIIIIIIIIIIII", Toast.LENGTH_SHORT).show();
                        sendNotification("VastiGruha", "Fire Emergency ! All students evacuate Now !!",3);
                    }
//                    else if (currentValue.equals("Rejected")) {
//                        sendNotification("VastiGruha", "Check Leave Updates");
//                    }

                    // Update the last notified value
                    fLast1 = fireDetection;
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                // Failed to read value
                Log.w("TAG", "Failed to read value.", error.toException());
            }
        });

        fireDetectionRef2.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {

                // Get the value of the data
                String fireDetection = dataSnapshot.getValue(String.class);

//                assert fireDetection != null;
                if (fireDetection == null) return;

                if (!fireDetection.equals(fLast2)) {
                    // Only send a notification if the value has changed
//                    Toast.makeText(MyForegroundService.this, ""+fireDetection, Toast.LENGTH_SHORT).show();
                    if (fireDetection.equals("Fire detected")) {
//                        Toast.makeText(MyForegroundService.this, "IIIIIIIIIIIII", Toast.LENGTH_SHORT).show();
                        sendNotification("VastiGruha", "Fire Emergency ! All students evacuate Now !!",3);
                    }
//                    else if (currentValue.equals("Rejected")) {
//                        sendNotification("VastiGruha", "Check Leave Updates");
//                    }

                    // Update the last notified value
                    fLast2 = fireDetection;
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                // Failed to read value
                Log.w("TAG", "Failed to read value.", error.toException());
            }
        });

        fireDetectionRef3.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {

                // Get the value of the data
                String fireDetection = dataSnapshot.getValue(String.class);

//                assert fireDetection != null;
                if (fireDetection == null) return;

                if (!fireDetection.equals(fLast3)) {
                    // Only send a notification if the value has changed
//                    Toast.makeText(MyForegroundService.this, ""+fireDetection, Toast.LENGTH_SHORT).show();
                    if (fireDetection.equals("Fire detected")) {
//                        Toast.makeText(MyForegroundService.this, "IIIIIIIIIIIII", Toast.LENGTH_SHORT).show();
                        sendNotification("VastiGruha", "Fire Emergency ! All students evacuate Now !!",3);
                    }
//                    else if (currentValue.equals("Rejected")) {
//                        sendNotification("VastiGruha", "Check Leave Updates");
//                    }

                    // Update the last notified value
                    fLast3 = fireDetection;
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                // Failed to read value
                Log.w("TAG", "Failed to read value.", error.toException());
            }
        });

        fireDetectionRef4.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {

                // Get the value of the data
                String fireDetection = dataSnapshot.getValue(String.class);

//                assert fireDetection != null;
                if (fireDetection == null) return;

                if (!fireDetection.equals(fLast4)) {
                    // Only send a notification if the value has changed
//                    Toast.makeText(MyForegroundService.this, ""+fireDetection, Toast.LENGTH_SHORT).show();
                    if (fireDetection.equals("Fire detected")) {
//                        Toast.makeText(MyForegroundService.this, "IIIIIIIIIIIII", Toast.LENGTH_SHORT).show();
                        sendNotification("VastiGruha", "Fire Emergency ! All students evacuate Now !!",3);
                    }
//                    else if (currentValue.equals("Rejected")) {
//                        sendNotification("VastiGruha", "Check Leave Updates");
//                    }

                    // Update the last notified value
                    fLast4 = fireDetection;
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                // Failed to read value
                Log.w("TAG", "Failed to read value.", error.toException());
            }
        });

        fireDetectionRef5.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {

                // Get the value of the data
                String fireDetection = dataSnapshot.getValue(String.class);

//                assert fireDetection != null;
                if (fireDetection == null) return;

                if (!fireDetection.equals(fLast5)) {
                    // Only send a notification if the value has changed
//                    Toast.makeText(MyForegroundService.this, ""+fireDetection, Toast.LENGTH_SHORT).show();
                    if (fireDetection.equals("Fire detected")) {
//                        Toast.makeText(MyForegroundService.this, "IIIIIIIIIIIII", Toast.LENGTH_SHORT).show();
                        sendNotification("VastiGruha", "Fire Emergency ! All students evacuate Now !!",3);
                    }
//                    else if (currentValue.equals("Rejected")) {
//                        sendNotification("VastiGruha", "Check Leave Updates");
//                    }

                    // Update the last notified value
                    fLast5 = fireDetection;
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                // Failed to read value
                Log.w("TAG", "Failed to read value.", error.toException());
            }
        });

        fireDetectionRef6.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {

                // Get the value of the data
                String fireDetection = dataSnapshot.getValue(String.class);

//                assert fireDetection != null;
                if (fireDetection == null) return;

                if (!fireDetection.equals(fLast6)) {
                    // Only send a notification if the value has changed
//                    Toast.makeText(MyForegroundService.this, ""+fireDetection, Toast.LENGTH_SHORT).show();
                    if (fireDetection.equals("Fire detected")) {
//                        Toast.makeText(MyForegroundService.this, "IIIIIIIIIIIII", Toast.LENGTH_SHORT).show();
                        sendNotification("VastiGruha", "Fire Emergency ! All students evacuate Now !!",3);
                    }
//                    else if (currentValue.equals("Rejected")) {
//                        sendNotification("VastiGruha", "Check Leave Updates");
//                    }

                    // Update the last notified value
                    fLast6 = fireDetection;
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                // Failed to read value
                Log.w("TAG", "Failed to read value.", error.toException());
            }
        });

        lastUserRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {

                // Get the value of the data
                lastUserC = dataSnapshot.getValue(String.class);

//                assert lastUser != null;
                if (lastUserC == null) return;

                if (!lastUserC.equals(lastUserL)) {
                    // Only send a notification if the value has changed
//                    Toast.makeText(MyForegroundService.this, currentValue, Toast.LENGTH_SHORT).show();
                    sendNotification("VastiGruha",lastUserC+" accessed the Mess",6);
                    // Update the last notified value
                    lastUserL = lastUserC;

//                    notificationRef.setValue("null");
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                // Failed to read value
                Log.w("TAG", "Failed to read value.", error.toException());
            }
        });

        relayStatusRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                // Get the value of the data
                relayStatus = dataSnapshot.getValue(String.class);

//                assert relayStatus != null;
                if (relayStatus == null) return;

                if (!relayStatus.equals(lastRelayStatus)) {
                    // Only send a notification if the value has changed
//                    Toast.makeText(MyForegroundService.this, currentValue, Toast.LENGTH_SHORT).show();
                    if (relayStatus.equals("ON")) {
                        sendNotification("VastiGruha", lastUserC+" has Opened the Mess",4);
                    } else if (relayStatus.equals("OFF")) {
                        sendNotification("VastiGruha", lastUserC+" has Closed the Mess",4);
                    }

                    // Update the last notified value
                    lastRelayStatus = relayStatus;
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                // Failed to read value
                Log.w("TAG", "Failed to read value.", error.toException());
            }
        });
    }

    private void sendNotification(String title, String message, Integer notificationId) {
        NotificationManager manager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        Notification notification = createNotification(title, message);
        manager.notify(notificationId, notification);
    }

    private Notification createNotification(String title, String message) {
        return new NotificationCompat.Builder(this, "DBServiceChannel")
                .setContentTitle(title)
                .setContentText(message)
                .setSmallIcon(R.drawable.ic_notification)
                .build();
    }
}