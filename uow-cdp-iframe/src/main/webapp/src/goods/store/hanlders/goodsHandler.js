const handlers = {
  SET_GOODS_PROPS: (state, action) => {
    return Object.assign({}, state, { props: action.data });
  },
  SET_GOODS_EVENTS: (state, action) => {
    return Object.assign({}, state, { events: action.data });
  },
  SET_GOODS_RELATIONS: (state, action) => {
    return Object.assign({}, state, { relations: action.data });
  },
};

export default handlers;
