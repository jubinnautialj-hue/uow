const handlers = {
  ['NEXT_STEP'](state, action) {
    return ++state;
  },
  ['PREV_STEP'](state, action) {
    return --state;
  },
};

export default handlers;
