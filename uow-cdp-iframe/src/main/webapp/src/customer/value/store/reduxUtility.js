import { connect } from 'react-redux';
import * as actions from './actions/index';

export function createReducer(initialState, handlers) {
  return (state, action) => {
    if (typeof state === 'undefined') {
      return initialState;
    }

    const handler = handlers[action.type];
    if (!handler) {
      return state;
    }

    return handler(state, action);
  };
}

export function connectComponent(options) {
  let mapStateToProps = function (state) {
    let props = {};
    options.stateProps.forEach(function (eachStateProp) {
      if (typeof eachStateProp === 'undefined') {
        return;
      }
      props[eachStateProp] = state[eachStateProp];
    });
    return props;
  };

  let actionProps = {};
  options.actionProps.forEach(function (eachActionProp) {
    if (typeof actions[eachActionProp] === 'undefined') {
      console.error("Warning: Undefined actionProp '" + eachActionProp);
      return;
    }
    actionProps[eachActionProp] = actions[eachActionProp];
  });

  return connect(mapStateToProps, actionProps)(options.component);
}
