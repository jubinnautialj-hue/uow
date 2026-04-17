const FETCH_LIST_COLS = 'FETCH_LIST_COLS';
const FETCH_LIST_COLS_FULFILLED = 'FETCH_LIST_COLS_FULFILLED';
const FETCH_CUSTOMER_LIST = 'FETCH_CUSTOMER_LIST';
const UPDATE_CUSTOMER_LIST = 'UPDATE_CUSTOMER_LIST';
const CLEAR_CUSTOMER_LIST = 'CLEAR_CUSTOMER_LIST';

const initState = {
  rows: [],
  records: 0,
  total: 0,
  page: 1,
  pageSize: 20,
  sidx: 'dateCreated',
  sord: 'desc',
  headers: [],
  loading: false,
};

export function customerListReducer(state = initState, action) {
  switch (action.type) {
    case FETCH_CUSTOMER_LIST:
      return {
        ...state,
        rows: action.data.rows,
        //records: action.data.records,
        //total: action.data.total,
        loading: false,
      };
    case 'Set_Pagination':
      return {
        ...state,
        records: action.data.records,
      };
    case FETCH_LIST_COLS_FULFILLED:
      return {
        ...state,
        ...action.payload,
      };
    case FETCH_LIST_COLS:
      return {
        ...state,
        ...action.data,
      };
    case UPDATE_CUSTOMER_LIST:
      return {
        ...state,
        ...action.data,
      };
    case LOADING_CUSTOMER_LIST:
      return {
        ...state,
        loading: true,
      };
    case CLEAR_CUSTOMER_LIST:
      return initState;
    default:
      return state;
  }
}
