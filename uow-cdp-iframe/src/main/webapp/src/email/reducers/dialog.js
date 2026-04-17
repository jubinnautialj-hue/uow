/**
 * Created by huangling on 7/2/2017.
 */

import { DIALOG_TYPE } from '../../pagev2/constants/index';

const initialState = {
  dialogType: '',
  args: {},
};

const handlers = {
  [DIALOG_TYPE.SET_DIALOG]: (state, action) => {
    return {
      dialogType: action.dialogType,
      args: action.args,
    };
  },
};

export default function (state = initialState, action) {
  let handler = handlers[action.type];
  if (!handler) return state;
  return { ...state, ...handler(state, action) };
}
