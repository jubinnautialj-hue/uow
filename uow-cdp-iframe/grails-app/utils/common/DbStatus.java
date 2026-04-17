package common;

/**
 * 状态
 *
 * @author look
 */
public enum DbStatus {
  INIT,
  DOWNLOADED,
  DOWNLOADED_COMPLETE,

  // 读文件发送至kafka中
  SENDING,
  SENDING_COMPLETE,

  // 商品生成goodsId后续
  VIN_TO_GOODS,
  GOODS_TO_SPARK,
  GOODS_SPARK_COMPLETE,
  GOODS_SPARK_FAILED,

  // 客户圈选后续
  LIST_TO_DATA,
  DATA_TO_SPARK,
  DATA_SPARK_COMPLETE,
  DATA_SPARK_FAILED,

  // 圈选完成
  SYNCHRONOUS,

  // 启用/预估状态
  RUNNING,
  ESTIMATE,

  // 圈选完成/圈选中状态
  SUCCESS,
  FAIL,
  PROCESSING
}
