const mongoose = require('mongoose');
const bcrypt = require('bcryptjs');
const config = require('../config/database');

const InvalidArgumentException = require('./exceptions.js');
const isValidObjectId = require('./validation.js');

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
	if (!isValidObjectId(ownerId)) {
		throw new InvalidArgumentException('invalid ownerId');
	}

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
	if (!isValidObjectId(id) || !isValidObjectId(ownerId)) {
		throw new InvalidArgumentException('one or more parameters are invalid');
	}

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
//module.exports.getEventByTitle = async function(title, ownerId) {
//	try {
//		const query = { title: title, ownerId: ownerId };
//		const availableFields = { ownerId: 1, title: 1, location: 1, datetime: 1, description: 1, _id: 1 };

//		return await Event.findOne(query, availableFields);	
//	}
//	catch (err) {
//		return err;
//	}
	
//};



// addEvent: saves the event to the database
module.exports.addEvent = async function(newEvent) {
	if (!isValidObjectId(newEvent.ownerId) ||
		!isTitle(newEvent.title) ||
		!isLocation(newEvent.location) ||
		!isDatetime(newEvent.datetime) ||
		!isDescription(newEvent.description))
	{
		throw new InvalidArgumentException('one or more event fields are invalid');
	}

	try {
		return await newEvent.save();
	}
	catch (err) {
		throw err;
	}
};



// updateEvent: updates the event in the database
module.exports.updateEvent = async function(id, ownerId, updatedEvent) {
	if (!isValidObjectId(id) ||
		!isValidObjectId(ownerId) ||
		!isTitle(updatedEvent.title) ||
		!isLocation(updatedEvent.location) ||
		!isDatetime(updatedEvent.datetime) ||
		!isDescription(updatedEvent.description))
	{
		throw new InvalidArgumentException('one or more event fields are invalid');
	}

	try {
		return await Event.findOneAndUpdate({ _id: id, ownerId: ownerId }, updatedEvent, { returnDocument: "after" });
	}
	catch (err) {
		throw err;
	}
};



// searchEvents: searches for any events with a given string in the title, location, or description
module.exports.searchEvents = async function(ownerId, queryFields, querySearchTerm, queryStartDate, queryEndDate) {
	if (!isValidObjectId(ownerId) ||
		!isQueryFields(queryFields) ||
		!isQuerySearchTerm(querySearchTerm) ||
		!isDatetime(queryStartDate) ||
		!isDatetime(queryEndDate) ||
		(queryEndDate < queryStartDate))
	{
		throw new InvalidArgumentException('one or more search parameters are invalid');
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
		const dateRange = { $gte: queryStartDate, $lte: queryEndDate };
		const filter = { ownerId: ownerId, $or: orFields, datetime: dateRange };

		// perform search
		return await Event.find(filter);
	}
	catch (err) {
		throw err;
	}
};



// validation functions

function isTitle(title) {
	return (typeof title === 'string') && (title.length > 0) && (title.length < 65);
}

function isLocation(location) {
	return (typeof location === 'string') && (location.length >= 0) && (location.length < 257);
}

function isDatetime(datetime) {
	let bigIntDatetime;

	try {
		bigIntDatetime = BigInt(datetime);
	}
	catch (err) {
		return false;
	}

	return true;
}

function isDescription(description) {
	return (typeof description === 'string') && (description.length >= 0) && (description.length < 513);
}

function isQueryField(field) {
	return (typeof field === 'string') && ((field === 'title') || (field === 'location') || (field === 'description'));
}

function isQueryFields(fields) {
	if (!Array.isArray(fields)) {
		return false;
	}

	for (const field of fields) {
		if (!isQueryField(field)) {
			return false;
		}
	}

	return true;
}

// search term can be no longer than the longest field (description)
function isQuerySearchTerm(searchTerm) {
	return (typeof searchTerm === 'string') && (searchTerm.length >= 0) && (searchTerm.length < 513);
}