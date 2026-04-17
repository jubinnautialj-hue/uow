const handlers = {
  ['FETCH_USER_INFO'](state, action) {
    return Object.assign({}, action.user);
  },
};

export default handlers;
