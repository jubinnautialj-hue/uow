import { combineReducers } from 'redux';
import { createReducer } from './reduxUtility';
import mainMenuHandler from './hanlders/mainMenuHandler';
import filterHandler from './hanlders/filterHandler';
import goodsHandler from './hanlders/goodsHandler';

const mainMenu = createReducer(
  {
    title: '',
  },
  mainMenuHandler
);

const filter = createReducer(
  {
    metas: null,
    loading: true,
  },
  filterHandler
);

const goods = createReducer(
  {
    relations: [],
    props: [],
    events: [],
  },
  goodsHandler
);

export const rights = createReducer(null, {});

export default combineReducers({
  mainMenu,
  filter,
  goods,
  rights,
});
