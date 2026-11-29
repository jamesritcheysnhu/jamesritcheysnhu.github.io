package com.zybooks.eventtracker.networkmodel;

/* JSON output:

// POST
{
    "success": true,
    "msg": "event created",
    "event": {
        "ownerId": "6b0bac5b65ca5ff6c45e96e8",
        "title": "another test",
        "datetime": "9007199254740993",
        "description": "words about thing",
        "_id": "6b0bbaba7b9452d276541508",
        "__v": 0
    }
}

// GET
{
    "success": true,
    "msg": "event received",
    "event": {
        "_id": "6b0bbaba7b9452d276541508",
        "ownerId": "6b0bac5b65ca5ff6c45e96e8",
        "title": "another test",
        "datetime": "9007199254740993",
        "description": "words about thing"
    }
}

// PUT
{
    "success": true,
    "msg": "event updated",
    "event": {
        "_id": "6b0bbaba7b9452d276541508",
        "ownerId": "6b0bac5b65ca5ff6c45e96e8",
        "title": "another test",
        "datetime": "9007199254740993",
        "description": "more words about thing",
        "__v": 0
    }
}

// DELETE
{
    "success": true,
    "msg": "event deleted",
    "id": "6b0bbaba7b9452d276541508"
}
 */
public class EventResponse {
    public boolean success;  // responded successfully
    public String msg;  // contains notices and errors
    public NetEvent event; // the event belonging to user
}
