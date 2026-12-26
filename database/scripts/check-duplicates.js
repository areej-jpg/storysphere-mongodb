// Read-only report of data that the startup migration would change.
const ci = { locale: 'en', strength: 2 };
function duplicates(collection, keys, match, options) {
  const id = Object.fromEntries(keys.map((k) => [k, '$' + k]));
  const found = db.getCollection(collection).aggregate([
    { $match: match },
    { $group: { _id: id, ids: { $push: '$_id' } } },
    { $match: { 'ids.1': { $exists: true } } },
  ], options || {}).toArray();
  print(`${collection} by ${keys.join('+')}: ${found.length} duplicate group(s)`);
  found.forEach(printjson);
}
for (const target of ['bookId', 'movieId']) {
  const match = { [target]: { $type: 'number' } };
  duplicates('ratings', ['userId', target], match);
  duplicates('reviews', ['userId', target], match);
  duplicates('library_items', ['libraryId', target], match);
}
duplicates('review_likes', ['reviewId', 'userId'], {});
duplicates('user_follows', ['followerId', 'followingId'], {});
for (const field of ['username', 'email']) {
  duplicates('users', [field], { [field]: { $type: 'string' } }, { collation: ci });
}
