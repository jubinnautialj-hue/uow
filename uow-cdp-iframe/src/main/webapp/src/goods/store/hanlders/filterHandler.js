const handlers = {
  SET_FILTER_METAS: (state, action) => {
    return Object.assign({}, state, { metas: action.data });
  },
  SET_FILTER_LOADING: (state, action) => {
    return Object.assign({}, state, { loading: action.data });
  },
};

export default handlers;
