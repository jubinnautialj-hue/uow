import { applyMiddleware, createStore, combineReducers } from 'redux';
import thunk from 'redux-thunk';
import promise from 'redux-promise';
import { createLogger } from 'redux-logger';
import * as reducers from './reducers';

export default function configureStore(preload) {
  let middlewares = [thunk, promise];
  if (process.env.NODE_ENV !== 'production') {
    middlewares.push(createLogger());
  }
  return createStore(combineReducers(reducers), preload, applyMiddleware(...middlewares));
}
