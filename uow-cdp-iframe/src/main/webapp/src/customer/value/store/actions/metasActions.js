import { message } from 'antd';
import moment from 'moment';
var { getMetas } = require('@convertlab/ui-common').filter.waitData;
/**
 * 获取metas
 */
export function fetchMetas() {
  return (dispatch, getState) => {
    let { metas } = getState();
    if (metas.isFetched) {
      return;
    }
    dispatch({
      type: 'FETCHING_METAS',
    });

    getMetas()
      .then((ruleList) => {
        dispatch({
          type: 'FETCHED_METAS',
          data: { metas: ruleList },
        });
      })
      .catch((err) => {
        dispatch({
          type: 'METAS_ERROR',
          error: err,
        });
      });
  };
}
