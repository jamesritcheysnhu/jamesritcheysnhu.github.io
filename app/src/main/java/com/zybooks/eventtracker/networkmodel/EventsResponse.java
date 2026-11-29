package com.zybooks.eventtracker.networkmodel;

import java.util.List;

/* JSON output ex:
{
    "success": true,
    "msg": "events received",
    "events": [
        {
            "_id": "6b0bb7e91ba8d994c914ed14",
            "ownerId": "6b0bac5b65ca5ff6c45e96e8",
            "title": "Event test 1",
            "datetime": "9007199254740993",
            "description": "this is a test"
        }
    ]
}
 */
public class EventsResponse {
    public boolean success;  // responded successfully
    public String msg;  // contains notices and errors
    public List<NetEvent> events;  // the events owned by the user
}
