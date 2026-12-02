package com.ollieapps.collegeplanner;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import com.ollieapps.collegeplanner.Backend.BackupManager;
import com.ollieapps.collegeplanner.Backend.HomeworkItem;
import com.ollieapps.collegeplanner.Backend.TimetableItem;
import java.util.Collections;
import org.json.JSONException;
import org.junit.Test;

public class BackupManagerTest {

    @Test
    public void serializeAndDeserialize_roundTripsTimetableAndHomework() throws JSONException {
        TimetableItem t1 = new TimetableItem();
        t1.setId(1);
        t1.setSubject("Maths");
        t1.setTeacher("Mr Thomas");
        t1.setRoom("B103");
        t1.setColour(null);

        HomeworkItem h1 = new HomeworkItem();
        h1.setData("Integration Sheet");
        h1.setDueDate("2026-12-10");
        h1.setSubject("Maths");
        h1.setTeacher("Mr Thomas");
        h1.setPriority("High");

        String json = BackupManager.serialize(
                Collections.singletonList(t1),
                Collections.singletonList(h1),
                "2026-12-02T19:45:00Z");

        BackupManager.BackupPayload parsed = BackupManager.deserialize(json);
        assertEquals(BackupManager.SCHEMA_VERSION, parsed.schemaVersion);
        assertEquals("2026-12-02T19:45:00Z", parsed.exportedAt);

        assertEquals(1, parsed.timetable.size());
        assertEquals(1, parsed.timetable.get(0).getId());
        assertEquals("Maths", parsed.timetable.get(0).getSubject());
        assertEquals("Mr Thomas", parsed.timetable.get(0).getTeacher());
        assertEquals("B103", parsed.timetable.get(0).getRoom());
        assertNull(parsed.timetable.get(0).getColour());

        assertEquals(1, parsed.homework.size());
        assertEquals("Integration Sheet", parsed.homework.get(0).getData());
        assertEquals("2026-12-10", parsed.homework.get(0).getDueDate());
        assertEquals("Maths", parsed.homework.get(0).getSubject());
        assertEquals("Mr Thomas", parsed.homework.get(0).getTeacher());
        assertEquals("High", parsed.homework.get(0).getPriority());
    }

    @Test
    public void deserialize_handlesEmptyListsAndNullOptionalFields() throws JSONException {
        String json = "{\"schemaVersion\":1,\"timetable\":[{}],\"homework\":[]}";
        BackupManager.BackupPayload parsed = BackupManager.deserialize(json);
        assertEquals(1, parsed.timetable.size());
        assertEquals("", parsed.timetable.get(0).getSubject());
        assertNull(parsed.timetable.get(0).getColour());
        assertEquals(0, parsed.homework.size());
    }

    @Test(expected = JSONException.class)
    public void deserialize_rejectsUnsupportedSchemaVersion() throws JSONException {
        BackupManager.deserialize("{\"schemaVersion\":99,\"timetable\":[],\"homework\":[]}");
    }

    @Test(expected = JSONException.class)
    public void deserialize_rejectsHomeworkWithoutData() throws JSONException {
        BackupManager.deserialize("{\"schemaVersion\":1,\"timetable\":[],\"homework\":[{\"dueDate\":\"2026-12-10\"}]}");
    }

    @Test(expected = JSONException.class)
    public void deserialize_rejectsEmptyString() throws JSONException {
        BackupManager.deserialize("   ");
    }
}
