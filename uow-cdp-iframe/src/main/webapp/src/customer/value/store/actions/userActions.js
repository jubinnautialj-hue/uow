var UserService = require('@convertlab/ui-common').service.user.user;

/**
 * 获取当前用户信息
 */
export function fetchUserInfo() {
  return (dispatch, getState) => {
    UserService.userInfo().then((user) => {
      dispatch({
        type: 'FETCH_USER_INFO',
        user,
      });
    });
  };
}
