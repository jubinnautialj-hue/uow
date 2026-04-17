export function getMainMenu() {
  return (dispatch, getState) => {
    dispatch({
      type: 'GET_MAIN_MENU',
    });
  };
}

export function setMainMenu(data) {
  return (dispatch, getState) => {
    dispatch({
      type: 'SET_MAIN_MENU',
      data: data,
    });
  };
}
