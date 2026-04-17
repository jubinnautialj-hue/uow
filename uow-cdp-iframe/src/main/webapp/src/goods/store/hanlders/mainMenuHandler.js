const handlers = {
  SET_MAIN_MENU: (state, action) => {
    return Object.assign({}, state, action.data);
  },

  GET_MAIN_MENU: (state, action) => {
    return state;
  },
};

export default handlers;
