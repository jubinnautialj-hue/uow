/**
 * Created by huangling on 5/7/2017.
 */

import * as ACTIONS from '../constants/index';

const initialState = {
  applied: false,
  quota: {},
  available: false,
  email: null,
};

const handlers = {
  [ACTIONS.SET_QUOTA]: (state, action) => {
    return { quota: action.quota };
  },
  [ACTIONS.SET_AVAILABLE]: (state, action) => {
    return { available: action.available };
  },
  [ACTIONS.SET_APPLIED]: (state, action) => {
    return { applied: action.applied };
  },
  [ACTIONS.SET_PREVIEW]: (state, action) => {
    return { email: action.email };
  },
};

export default function (state = initialState, action) {
  let handler = handlers[action.type];
  if (!handler) return state;
  return { ...state, ...handler(state, action) };
}
