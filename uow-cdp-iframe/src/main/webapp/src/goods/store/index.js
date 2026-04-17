import { applyMiddleware, createStore } from 'redux';
import thunk from 'redux-thunk';
import rootReducer from './reducer';

const middlewares = [thunk];

const getStore = (preloadStates) =>
  createStore(rootReducer, preloadStates, applyMiddleware(...middlewares));

export default getStore;
