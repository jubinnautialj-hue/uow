const handlers = {
  ['FETCHING_METAS'](state, action) {
    return Object.assign({}, state, {
      isFetching: true,
      isFetched: false,
      error: false,
    });
  },
  ['FETCHED_METAS'](state, action) {
    const { metas } = action.data;
    return Object.assign({}, state, {
      isFetching: false,
      isFetched: true,
      error: false,
      metas,
    });
  },
  ['METAS_ERROR'](state, action) {
    return Object.assign({}, state, {
      isFetching: false,
      error: action.error,
    });
  },
};

export default handlers;
