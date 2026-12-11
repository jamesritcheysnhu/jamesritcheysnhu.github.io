const mongoose = require('mongoose');
const bcrypt = require('bcryptjs');
const config = require('../config/database');



// event schema
const EventSchema = mongoose.Schema(
	{
		ownerId: {  // JWT user id
			type: String,
			required: true
		},
		title: {
			type: String,
			required: true
		},
		location: {
			type: String
		},
	    datetime: {  // Unix timestamp in ms
			type: BigInt,
			required: true,
			default: Date.now()
	    },
		description: {
			type: String
		}
	},
	{
		// datetime BigInt to String JSON conversion
	    toJSON: {
			transform(doc, ret) {
				if (typeof ret.datetime === 'bigint') {
					ret.datetime = ret.datetime.toString();
				}

				return ret;
			}
		}
	}
);



const Event = module.exports = mongoose.model('Event', EventSchema);

// getEvents: get all Events by a single owner
module.exports.getEvents = async function(ownerId) {
	try {
		const query = { ownerId: ownerId };
		const availableFields = { ownerId: 1, title: 1, location: 1, datetime: 1, description: 1, _id: 1 };

		return await Event.find(query, availableFields).sort({ datetime: -1 });
	}
	catch (err) {
		throw err;
	}
};



// getEventById: single Event lookup
module.exports.getEventById = async function(id, ownerId) {
	try {
		const query = { _id: id, ownerId: ownerId };
		const availableFields = { ownerId: 1, title: 1, location: 1, datetime: 1, description: 1, _id: 1 };

		return await Event.findOne(query, availableFields);
	}
	catch (err) {
		throw err;
	}
	
};



// getEventByTitle: basic title search
module.exports.getEventByTitle = async function(title, ownerId) {
	try {
		const query = { title: title, ownerId: ownerId };
		const availableFields = { ownerId: 1, title: 1, location: 1, datetime: 1, description: 1, _id: 1 };

		return await Event.findOne(query, availableFields);	
	}
	catch (err) {
		return err;
	}
	
};



// addEvent: saves the event to the database
module.exports.addEvent = async function(newEvent) {
	try {
		return await newEvent.save();
	}
	catch (err) {
		throw err;
	}
};



// updateEvent: updates the event in the database
module.exports.updateEvent = async function(id, ownerId, updatedEvent) {
	try {
		return await Event.findOneAndUpdate({ _id: id, ownerId: ownerId }, updatedEvent, { returnDocument: "after" });
	}
	catch (err) {
		throw err;
	}
};



// searchEvents: searches for any events with a given string in the title, location, or description
module.exports.searchEvents = async function(ownerId, queryFields, querySearchTerm, queryStartDate, queryEndDate) {
	let startDate;
	let endDate;

	// check if start and end dates translate to mongoose schema types
	try {
		startDate = BigInt(queryStartDate);
		endDate = BigInt(queryEndDate);
	}
	catch (err) {
		throw err;
	}

	// build search query from query inputs
	try {
		// TODO: strip query string of whitespace  
		// TODO: sanitize query string
		// create the field filter list: for each field, search it using querySearchTerm
		const orFields = queryFields.map(field => ({
			[field]: querySearchTerm
		}));
		// create the date range filter
		const dateRange = { $gte: startDate, $lte: endDate };
		const filter = { ownerId: ownerId, $or: orFields, datetime: dateRange };

		// perform search
		return await Event.find(filter);
	}
	catch (err) {
		throw err;
	}
};
