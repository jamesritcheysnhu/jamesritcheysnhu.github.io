const mongoose = require('mongoose');
const bcrypt = require('bcryptjs');
const config = require('../config/database');

const InvalidArgumentException = require('./exceptions.js');

// user schema
const UserSchema = mongoose.Schema({
	username: {
		type: String,
		required: true
	},
	password: {
		type: String,
		required: true
	}
});

const User = module.exports = mongoose.model('User', UserSchema);

module.exports.getUserById = async function(id) {
	try {
		return await User.findById(id);	
	}
	catch (err) {
		throw err;
	}
	
};

module.exports.getUserByUsername = async function(username) {
	if (!isUsername(username)) {
		throw new InvalidArgumentException('username is invalid');
	}
	try {
		const query = { username: username };
	
		return await User.findOne(query);	
	}
	catch (err) {
		return err;
	}
	
};

module.exports.addUser = async function(newUser) {
	// perform server-side validation
	if (!isUsername(newUser.username) || !isPassword(newUser.password)) {
		throw new InvalidArgumentException('username or password are invalid');
	}

	// attempt user save
	try {
		const salt = await bcrypt.genSalt(10);
		const hash = await bcrypt.hash(newUser.password, salt);
			
		newUser.password = hash;

		return await newUser.save();
	}
	catch (err) {
		throw err;
	}
};

module.exports.comparePassword = async function(candidatePassword, hash) {
	try {
		const isMatch = await bcrypt.compare(candidatePassword, hash);

		return isMatch;
	}
	catch (err) {
		throw err;
	}
};

/**
 * https://www.geeksforgeeks.org/javascript/username-validation-in-js-regex/
 * isUsername:
 * - must be between 8 and 20 chars long
 * - must begin with a letter
 */
function isUsername(username) {
	const pattern = /^[a-zA-Z][a-zA-Z0-9_]{7,19}$/;
	return (typeof username === 'string') && pattern.test(username);
}

/**
 * https://www.geeksforgeeks.org/java/how-to-validate-a-password-using-regular-expressions-in-java/
 * isPassword:
 * - contains at least 8 characters and at most 20 characters
 * - contains at least one digit
 * - contains at least one upper case alphabet
 * - contains at least one lower case alphabet
 * - contains at least one special character which includes !@#$%&*()-+=^
 * - doesn't contain any white space
 */
function isPassword(password) {
	const pattern = /^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=()-])(?=\S+$).{8,20}$/;
	return (typeof password === 'string') && pattern.test(password);
}

