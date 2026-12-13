// https://www.geeksforgeeks.org/node-js/how-to-check-if-a-string-is-valid-mongodb-objectid-in-node-js/
// Requiring ObjectId from mongoose npm package
const ObjectId = require('mongoose').Types.ObjectId;

// Validator function
function isValidObjectId(id) {
    
    if (typeof id === 'string') {
        const pattern = /^[0-9a-fA-F]{24}$/;
        return pattern.test(id);
    }
    return (id instanceof ObjectId) || ((id != null) && (id._bsontype === 'ObjectId'));
}

module.exports = isValidObjectId;
