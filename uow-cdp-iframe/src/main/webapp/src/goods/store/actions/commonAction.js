var { getFilterData } = require('@convertlab/ui-common').filter.waitGoodsData;

export function fetchFilterData(forceUpdate = false) {
  return (dispatch, getState) => {
    dispatch({ type: 'SET_FILTER_LOADING', data: true });
    getFilterData(forceUpdate).then((metas) => {
      dispatch({ type: 'SET_FILTER_METAS', data: metas });
      dispatch({ type: 'SET_FILTER_LOADING', data: false });
    });
  };
}
