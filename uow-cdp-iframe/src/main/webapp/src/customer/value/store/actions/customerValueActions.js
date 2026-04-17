import { message } from 'antd';
import moment from 'moment';
import {
  apiGetDraftRule,
  apiGetRecordList,
  apiGetRecord,
  apiPostRecord,
  apiPutRecord,
  apiDeleteRecord,
  apiApplyRecord,
} from '../../apis/customerValueApi';

/**
 * 获取客户打分设置记录
 */
export function getCustomerScoreRuleList() {
  return (dispatch, getState) => {
    dispatch({
      type: 'FETCHING_CUSTOMER_SCORE_RULE',
    });

    let { scoringSettingRecordID = 0 } = getState();

    Promise.all([apiGetDraftRule(), apiGetRecordList()])
      .then(
        ([
          { data: draftRule },
          {
            data: { rows: ruleList },
          },
        ]) => {
          if (ruleList.length == 0) {
            const draftInfo = {
              ...draftRule,
              id: 0,
              lastUpdated: moment().format('YYYY-MM-DD HH:mm:ss'),
            };
            ruleList.push(draftInfo);
          }

          dispatch({
            type: 'FETCH_SCORING_SETTING_DRAFT_RECORD',
            scoringSettingDraftRecord: draftRule,
          });

          dispatch({
            type: 'FETCHED_CUSTOMER_SCORE_RULE',
            data: { list: ruleList },
          });

          const activeItems = ruleList.filter(
            (r) =>
              (r.status === 'active' && scoringSettingRecordID == 0) ||
              r.id == scoringSettingRecordID
          );

          if (activeItems.length > 0) {
            dispatch(selectScoringSettingRecordID(activeItems[0].id));
          } else {
            dispatch(selectScoringSettingRecordID(ruleList[0].id));
          }
        }
      )
      .catch((err) => {
        dispatch({
          type: 'CUSTOMER_SCORE_RULE_ERROR',
          error: err,
        });
      });
  };
}

/**
 * 选择客户打分设置记录ID
 */
export function selectScoringSettingRecordID(scoringSettingRecordID, originId) {
  return (dispatch, getState) => {
    dispatch({
      type: 'SELECT_SCORING_SETTING_RECORD_ID',
      scoringSettingRecordID,
      originId,
    });

    if (scoringSettingRecordID) {
      dispatch(fetchScoringSettingRecord(scoringSettingRecordID));
    } else {
      if (originId) {
        dispatch(fetchOriginScoringSettingRecord(originId));
      } else {
        const scoringSettingDraftRecord = { ...getState().scoringSettingDraftRecord };
        dispatch(selectScoringSettingRecord(scoringSettingDraftRecord));
      }
    }
  };
}

/**
 * 选择客户打分设置记录
 */
export function selectScoringSettingRecord(scoringSettingRecord) {
  return {
    type: 'SELECT_SCORING_SETTING_RECORD',
    scoringSettingRecord,
  };
}

/**
 *  添加客户打分设置记录
 */
export function addScoringSettingRecord(scoringSettingRecord) {
  return {
    type: 'ADD_SCORING_SETTING_RECORD',
    scoringSettingRecord,
  };
}

/**
 *  复制客户打分设置记录
 */
export function copyScoringSettingRecord(scoringSettingRecord) {
  return {
    type: 'COPY_SCORING_SETTING_RECORD',
    scoringSettingRecord,
  };
}

/**
 * 获取客户打分设置记录
 */
export function fetchOriginScoringSettingRecord(id) {
  return (dispatch, getState) => {
    apiGetRecord(id).then((res) => {
      res = res.data;

      if (!res.error) {
        dispatch({
          type: 'COPY_ORIGIN_SCORING_SETTING_RECORD',
          scoringSettingRecord: res,
        });
      } else {
        message.error('获取客户打分设置记录失败');
      }
    });
  };
}

/**
 * 获取客户打分设置记录
 */
export function fetchScoringSettingRecord(id) {
  return (dispatch, getState) => {
    apiGetRecord(id).then((res) => {
      res = res.data;

      if (!res.error) {
        const { scoringSettingDraftRecord } = getState();
        const { props } = scoringSettingDraftRecord;
        res.props.meta.map((attr) => {
          attr.label = props.meta.find((m) => m.name == attr.name).label;
        });
        dispatch({
          type: 'FETCH_SCORING_SETTING_RECORD',
          scoringSettingRecord: res,
        });
      } else {
        message.error('获取客户打分设置记录失败');
      }
    });
  };
}

/**
 * 新建客户打分设置记录
 */
export function newScoringSettingRecord(scoringSettingRecord, isApply = false) {
  return (dispatch, getState) => {
    let {
      customerScoreRule: { isSubmitting },
    } = getState();
    console.log('isSubmitting', isSubmitting);
    dispatch({
      type: 'SAVE_CUSTOMER_SCORE_RULE',
      status: true,
    });

    apiPostRecord(scoringSettingRecord).then((res) => {
      res = res.data;

      if (!res.error) {
        message.success('新建客户打分设置记录成功');
        dispatch(selectScoringSettingRecordID(res.id));
        if (isApply) {
          dispatch(applyScoringSettingRecord(res.id));
        } else {
          dispatch(getCustomerScoreRuleList());
        }
      } else {
        message.error('新建客户打分设置记录失败');
      }
      setTimeout(() => {
        dispatch({
          type: 'SAVE_CUSTOMER_SCORE_RULE',
          status: false,
        });
      }, 2000);
    });
  };
}

/**
 * 修改客户打分设置记录
 */
export function saveScoringSettingRecord(scoringSettingRecord, isApply = false) {
  return (dispatch, getState) => {
    let {
      customerScoreRule: { isSubmitting },
    } = getState();
    // let { id = 0, name, events, props } = scoringSettingRecord;
    // const data = {
    //   id,
    //   name,
    //   props: {
    //     factor: props.factor,
    //     meta: props.meta.map(p => { return { scoreDefinitions: p.scoreDefinitions }; })
    //     // meta: {
    //     //   scoreDefinitions: [...props.meta.scoreDefinitions]
    //     // }
    //   },
    //   events: {
    //     factor: events.factor,
    //     meta: events.meta.map(p => { return { scoreDefinitions: p.scoreDefinitions }; })
    //     // meta: {
    //     //   scoreDefinitions: [...events.meta.scoreDefinition]
    //     // }
    //   }
    // };
    if (isSubmitting) {
      message.info('数据正在保存中...请勿重复保存');
      return;
    }
    if (scoringSettingRecord.id == 0) {
      dispatch(newScoringSettingRecord(scoringSettingRecord, isApply));
    } else {
      dispatch({
        type: 'SAVE_CUSTOMER_SCORE_RULE',
        status: true,
      });
      apiPutRecord(scoringSettingRecord).then((res) => {
        res = res.data;

        if (!res.error) {
          message.success('修改客户打分设置记录成功');
          if (isApply) {
            dispatch(applyScoringSettingRecord(scoringSettingRecord.id));
          } else {
            dispatch(getCustomerScoreRuleList());
          }
        } else {
          message.error('修改客户打分设置记录失败,请稍后再试');
        }
        setTimeout(() => {
          dispatch({
            type: 'SAVE_CUSTOMER_SCORE_RULE',
            status: false,
          });
        }, 2000);
      });
    }
  };
}

/**
 * 删除客户打分设置记录
 */
export function deleteScoringSettingRecord(id) {
  return (dispatch, getState) => {
    dispatch({
      type: 'DELETING_CUSTOMER_SCORE_RULE',
      data: id,
    });

    if (id == 0) {
      dispatch({
        type: 'DELETED_CUSTOMER_SCORE_RULE',
        data: id,
      });

      dispatch(getCustomerScoreRuleList());
      return;
    } else {
      apiDeleteRecord(id).then((res) => {
        res = res.data;
        dispatch({
          type: 'DELETED_CUSTOMER_SCORE_RULE',
          data: res,
        });

        dispatch(selectScoringSettingRecordID(0));
        if (!res.error) {
          message.success('删除客户打分设置记录成功');
          dispatch(getCustomerScoreRuleList());
        } else {
          message.error('删除客户打分设置记录失败,请稍后再试');
        }
      });
    }
  };
}

/**
 * 应用客户打分设置记录
 */
export function applyScoringSettingRecord(id) {
  return (dispatch, getState) => {
    apiApplyRecord(id).then((res) => {
      res = res.data;

      if (!res.error) {
        message.success('应用客户打分设置记录成功');
      } else {
        message.error('应用客户打分设置记录失败,请稍后再试');
      }

      dispatch(getCustomerScoreRuleList());
    });
  };
}

/**
 * 切换显示类型
 */
export function changeShowType(showType) {
  return {
    type: 'CHANGE_SHOW_TYPE',
    showType,
  };
}

//修改权重
export function changeFactor(factor) {
  return {
    type: 'CHANGE_FACTOR',
    factor,
  };
}

//
export function toggleShowMore() {
  return {
    type: 'TOGGLE_SHOW_MORE',
  };
}
