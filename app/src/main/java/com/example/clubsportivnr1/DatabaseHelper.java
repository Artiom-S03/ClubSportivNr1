
package com.example.clubsportivnr1;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.os.Bundle;
import android.database.Cursor;
import android.content.ContentValues;

import java.util.ArrayList;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "ClubSportiv.db";
    private static final int DATABASE_VERSION = 4;

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        String createTable = "CREATE TABLE members (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT, " +
                "surname TEXT, " +
                "phone TEXT, " +
                "gender TEXT, " +
                "training TEXT, " +
                "subscription TEXT, " +
                "weightLoss INTEGER, " +
                "weight REAL, " +
                "height REAL, " +
                "bmi REAL, " +
                "enrollmentDate TEXT, " +
                "trainingTime TEXT DEFAULT '09:00', " +
                "memberActive INTEGER DEFAULT 1, " +
                "fitnessGoal INTEGER DEFAULT 50)";

        db.execSQL(createTable);
    }

    // Actualizam structura bazei de date fara a pierde membrii existenti
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {

        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE members ADD COLUMN weight REAL");
            db.execSQL("ALTER TABLE members ADD COLUMN height REAL");
            db.execSQL("ALTER TABLE members ADD COLUMN bmi REAL");
        }

        if (oldVersion < 3) {
            db.execSQL("ALTER TABLE members ADD COLUMN enrollmentDate TEXT");
        }

        if (oldVersion < 4) {
            db.execSQL("ALTER TABLE members ADD COLUMN trainingTime TEXT DEFAULT '09:00'");
            db.execSQL("ALTER TABLE members ADD COLUMN memberActive INTEGER DEFAULT 1");
            db.execSQL("ALTER TABLE members ADD COLUMN fitnessGoal INTEGER DEFAULT 50");
        }
    }

    // Adaugare membru cu datele de baza
    public boolean insertMember(
            String name,
            String surname,
            String phone,
            String gender,
            String training,
            String subscription,
            boolean weightLoss) {

        return insertMember(
                name, surname, phone, gender,
                training, subscription, weightLoss,
                0, 0, 0, "", "09:00", true, 50
        );
    }

    // Adaugare membru cu date fizice
    public boolean insertMember(
            String name,
            String surname,
            String phone,
            String gender,
            String training,
            String subscription,
            boolean weightLoss,
            double weight,
            double height,
            double bmi) {

        return insertMember(
                name, surname, phone, gender,
                training, subscription, weightLoss,
                weight, height, bmi, "", "09:00", true, 50
        );
    }

    // Adaugare membru cu data inscrierii
    public boolean insertMember(
            String name,
            String surname,
            String phone,
            String gender,
            String training,
            String subscription,
            boolean weightLoss,
            double weight,
            double height,
            double bmi,
            String enrollmentDate) {

        return insertMember(
                name, surname, phone, gender,
                training, subscription, weightLoss,
                weight, height, bmi, enrollmentDate,
                "09:00", true, 50
        );
    }

    // Adaugare membru cu toate datele
    public boolean insertMember(
            String name,
            String surname,
            String phone,
            String gender,
            String training,
            String subscription,
            boolean weightLoss,
            double weight,
            double height,
            double bmi,
            String enrollmentDate,
            String trainingTime,
            boolean memberActive,
            int fitnessGoal) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put("name", name);
        values.put("surname", surname);
        values.put("phone", phone);
        values.put("gender", gender);
        values.put("training", training);
        values.put("subscription", subscription);
        values.put("weightLoss", weightLoss ? 1 : 0);
        values.put("weight", weight);
        values.put("height", height);
        values.put("bmi", bmi);
        values.put("enrollmentDate", enrollmentDate);
        values.put("trainingTime", trainingTime);
        values.put("memberActive", memberActive ? 1 : 0);
        values.put("fitnessGoal", fitnessGoal);

        long result = db.insert("members", null, values);

        return result != -1;
    }

    // Citim toti membrii din baza de date
    public ArrayList<Bundle> getAllMembers() {

        ArrayList<Bundle> members = new ArrayList<>();

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery("SELECT * FROM members", null);

        if (cursor.moveToFirst()) {

            do {
                Bundle member = new Bundle();

                member.putInt("id",
                        cursor.getInt(cursor.getColumnIndexOrThrow("id")));

                member.putString("name",
                        cursor.getString(cursor.getColumnIndexOrThrow("name")));

                member.putString("surname",
                        cursor.getString(cursor.getColumnIndexOrThrow("surname")));

                member.putString("phone",
                        cursor.getString(cursor.getColumnIndexOrThrow("phone")));

                member.putString("gender",
                        cursor.getString(cursor.getColumnIndexOrThrow("gender")));

                member.putString("training",
                        cursor.getString(cursor.getColumnIndexOrThrow("training")));

                member.putString("subscription",
                        cursor.getString(cursor.getColumnIndexOrThrow("subscription")));

                member.putBoolean("weightLoss",
                        cursor.getInt(cursor.getColumnIndexOrThrow("weightLoss")) == 1);

                int weightIndex = cursor.getColumnIndexOrThrow("weight");
                int heightIndex = cursor.getColumnIndexOrThrow("height");
                int bmiIndex = cursor.getColumnIndexOrThrow("bmi");
                int dateIndex = cursor.getColumnIndexOrThrow("enrollmentDate");

                member.putString("weight",
                        cursor.isNull(weightIndex) ? "" : cursor.getString(weightIndex));

                member.putString("height",
                        cursor.isNull(heightIndex) ? "" : cursor.getString(heightIndex));

                member.putString("bmi",
                        cursor.isNull(bmiIndex) ? "" : cursor.getString(bmiIndex));

                member.putString("enrollmentDate",
                        cursor.isNull(dateIndex) ? "" : cursor.getString(dateIndex));

                member.putString("trainingTime",
                        cursor.getString(cursor.getColumnIndexOrThrow("trainingTime")));

                member.putBoolean("memberActive",
                        cursor.getInt(cursor.getColumnIndexOrThrow("memberActive")) == 1);

                member.putInt("fitnessGoal",
                        cursor.getInt(cursor.getColumnIndexOrThrow("fitnessGoal")));

                members.add(member);

            } while (cursor.moveToNext());
        }

        cursor.close();

        return members;
    }

    // Actualizare membru cu datele de baza
    public boolean updateMember(
            int id,
            String name,
            String surname,
            String phone,
            String gender,
            String training,
            String subscription,
            boolean weightLoss) {

        return updateMember(
                id, name, surname, phone, gender,
                training, subscription, weightLoss,
                0, 0, 0, "", "09:00", true, 50
        );
    }

    // Actualizare membru cu date fizice
    public boolean updateMember(
            int id,
            String name,
            String surname,
            String phone,
            String gender,
            String training,
            String subscription,
            boolean weightLoss,
            double weight,
            double height,
            double bmi) {

        return updateMember(
                id, name, surname, phone, gender,
                training, subscription, weightLoss,
                weight, height, bmi, "", "09:00", true, 50
        );
    }

    // Actualizare membru cu data inscrierii
    public boolean updateMember(
            int id,
            String name,
            String surname,
            String phone,
            String gender,
            String training,
            String subscription,
            boolean weightLoss,
            double weight,
            double height,
            double bmi,
            String enrollmentDate) {

        return updateMember(
                id, name, surname, phone, gender,
                training, subscription, weightLoss,
                weight, height, bmi, enrollmentDate,
                "09:00", true, 50
        );
    }

    // Actualizare membru cu toate datele
    public boolean updateMember(
            int id,
            String name,
            String surname,
            String phone,
            String gender,
            String training,
            String subscription,
            boolean weightLoss,
            double weight,
            double height,
            double bmi,
            String enrollmentDate,
            String trainingTime,
            boolean memberActive,
            int fitnessGoal) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put("name", name);
        values.put("surname", surname);
        values.put("phone", phone);
        values.put("gender", gender);
        values.put("training", training);
        values.put("subscription", subscription);
        values.put("weightLoss", weightLoss ? 1 : 0);
        values.put("weight", weight);
        values.put("height", height);
        values.put("bmi", bmi);
        values.put("enrollmentDate", enrollmentDate);
        values.put("trainingTime", trainingTime);
        values.put("memberActive", memberActive ? 1 : 0);
        values.put("fitnessGoal", fitnessGoal);

        int result = db.update(
                "members",
                values,
                "id = ?",
                new String[]{String.valueOf(id)}
        );

        return result > 0;
    }

    // Stergem un membru din baza de date
    public boolean deleteMember(int id) {

        SQLiteDatabase db = this.getWritableDatabase();

        int result = db.delete(
                "members",
                "id = ?",
                new String[]{String.valueOf(id)}
        );

        return result > 0;
    }
}
