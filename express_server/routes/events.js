const express = require('express');
const router = express.Router();
const passport = require('passport');
const jwt = require('jsonwebtoken');

const Event = require('../models/event');

// TODO: restricted content should display 403 forbidden
// the ownerId should be moved out of the model and checked here instead, or,
// the model method should return objects containing a value indicating ownership, e.g. empty/null vs non-empty ownerId

///////////////////////

router.get('/search', passport.authenticate('jwt', { session: false }), async (req, res) => {
	try {
		const ownerId = req.user._id;
		const fields = req.query.fields;
		const searchTerm = req.query.searchTerm;
		const startDate = req.query.startDate;
		const endDate = req.query.endDate;

		let events = null;

		// get all events if no valid filters present, otherwise get the filtered set of events
		if (!fields || fields.length === 0 || !searchTerm || searchTerm === "" || endDate < startDate) {
			events = await Event.getEvents(ownerId);
		}
		else {
			events = await Event.searchEvents(ownerId, fields, searchTerm, startDate, endDate);
		}

		// return event data for client
		return res.json({
			success: true,
			msg: 'events received',
			events: events
		});
	}
	catch (err) {
		res.status(500).json({
			success: false,
			msg: 'failed to search events',
			error: err.message
		});
	}

});






///////////////////////



// GET /events
// gets all events owned by requestor
router.get('/', passport.authenticate('jwt', { session: false }), async (req, res, next) => {
	try {
		const ownerId = req.user._id;

		const events = await Event.getEvents(ownerId);

		// return event data for client
		return res.json({
			success: true,
			msg: 'events received',
			events: events
		});
	}
	catch (err) {
		//console.error('Mongoose data access error details: ', err);

		return res.status(500).json({
			success: false,
			msg: 'failed to retrieve event list',
			error: err.message
		});
	}
});



// POST /events
// stores a single event
router.post('/', passport.authenticate('jwt', { session: false }), async (req, res) => {
	// check if datetime input correctly converts to BigInt type
	//let datetime;

	//try {
	//	datetime = BigInt(req.body.datetime);
	//}
	//catch (err) {
	//	console.error('BigInt data conversion failed: ', err);
	//	return res.status(400).json({
	//		success: false,
	//		msg: 'datetime requires BigInt data format',
	//		error: err.message
	//	});
	//}

	// TODO: for testing purposes ownerId is sent back to client, but is unnecessary for the most part
	// create the new event using the request input
	try {
		let newEvent = new Event({
			ownerId: req.user._id,
			title: req.body.title,
			location: req.body.location,
			datetime: req.body.datetime,
			description: req.body.description
		});

		// attempt to save event
		const savedEvent = await Event.addEvent(newEvent);
	
		// return upon successful creation
		return res.status(201).json({
			success: true,
			msg: 'event created',
			event: savedEvent
		});
	}
	catch (err) {
		console.error('Mongoose data access error details: ', err);
		return res.status(500).json({
			success: false,
			msg: 'failed to save event',
			error: err.message
		});
	}
});



// GET /events/:id
// gets a single event
router.get("/:id", passport.authenticate('jwt', { session: false }), async (req, res) => {
  try {
	const event = await Event.getEventById(req.params.id, req.user._id);

	if (event == null) {
		return res.status(404).json({
			success: false,
			msg: 'event not found',
			error: ""
		});
	}

	// response successful
	return res.json({
		success: true,
		msg: 'event received',
		event: event
	});
  }
  catch (err) {
		return res.status(500).json({
			success: false,
			msg: 'failed to retrieve event',
			error: err.message
		});
  }
});



// PUT /events/:id
// updates a single event
router.put('/:id', passport.authenticate('jwt', { session: false }), async (req, res) => {
	try {
		const updatedEvent = await Event.updateEvent(req.params.id, req.user.id, req.body)

		if (updatedEvent == null) {
			return res.status(404).json({
				success: false,
				msg: 'event not found',
				error: ""
			});
		}

		res.status(200).json({
			success: true,
			msg: 'event updated',
			event: updatedEvent
		});
	}
	catch (err) {
		res.status(500).json({
			success: false,
			msg: 'failed to update event',
			error: err.message
		});
	}
});



// DELETE /events/:id
// remove an event from the database
router.delete('/:id', passport.authenticate('jwt', { session: false }), async (req, res) => {
	try {
		const event = await Event.getEventById(req.params.id, req.user.id);

		if (event == null) {
			return res.status(404).json({
				success: false,
				msg: 'event not found',
				error: ""
			});
		}

		await event.deleteOne();

		res.status(200).json({
			success: true,
			msg: 'event deleted',
			id: req.params.id
		});
	}
	catch (err) {
		res.status(500).json({
			success: false,
			msg: 'failed to delete event',
			error: err.message
		});
	}
});



module.exports = router;
