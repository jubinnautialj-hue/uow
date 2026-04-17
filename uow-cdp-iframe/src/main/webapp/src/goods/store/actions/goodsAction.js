var GoodsService = require('@convertlab/ui-common').service.goods.goods;

export function fetchGoodsPorps(params) {
  GoodsService.getGoodsMetas('goods').then((res) => {
    if (!res.error) {
      setGoodsProps(res.rows);
    }
  });
}

export function setGoodsProps(data) {
  return (dispatch, getState) => {
    dispatch({
      type: 'SET_GOODS_PROPS',
      data,
    });
  };
}

export function setGoodsEvents(data) {
  return (dispatch, getState) => {
    dispatch({
      type: 'SET_GOODS_EVENTS',
      data,
    });
  };
}

export function setGoodsRelations(data) {
  return (dispatch, getState) => {
    dispatch({
      type: 'SET_GOODS_RELATIONS',
      data,
    });
  };
}
