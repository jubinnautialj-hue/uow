/**
 * Created by huangling on 5/7/2017.
 */
import { common } from '@convertlab/ui-common';
const thunkMiddleware = common.thunkmiddleware;
const { groupReducer } = common.reduxGroup;
import { createStore, combineReducers, applyMiddleware } from 'redux';
import email from './email';
import dialog from './dialog';
import meta from '../../pagev2/reducers/meta';
import page from '../../pagev2/reducers/page';

const reducer = combineReducers({
  groups: groupReducer,
  email: email,
  dialog: dialog,
  meta,
  page,
});

export default applyMiddleware(thunkMiddleware)(createStore)(reducer);
