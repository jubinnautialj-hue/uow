import { Alert, Spin, message } from '@convertlab/c-design';
import { service } from '@convertlab/ui-common';
import { Modal } from '@convertlab/uilib';
import React, { useEffect, useState } from 'react';

const MetaService = service.meta.meta;
export default function DelMetaDialog({ meta, onConfirm, onClose }) {
  const [loading, setLoading] = useState(true);
  const [canDelete, setCanDelete] = useState(false);
  const [count, setCount] = useState();

  async function getCount() {
    try {
      const count = await MetaService.udf.countUsedAttr(meta.name);
      setCanDelete(true);
      setCount(Number(count));
    } catch (e) {
      console.log(e);
    }
    setLoading(false);
  }

  async function onRemove() {
    setLoading(true);
    const name = meta.name;
    const { error } = await MetaService.udf.remove({ name });
    if (error === 'attribute ' + name + " already have data in database, can't delete.") {
      message.warning('该客户属性已经使用，无法删除！');
    } else {
      message.success('删除客户属性成功！');
      onConfirm();
      onClose();
    }
    setLoading(false);
  }

  useEffect(() => {
    getCount();
  }, []);

  let description = '';
  if (!canDelete) {
    description = '提示：统计客户属性使用情况出错了！';
  } else {
    if (meta.type === 'Boolean') {
      const dv = meta.defaultValue === true || meta.defaultValue === 'true';
      const defaultValueDesc = `该属性默认值是 '${dv ? '是' : '否'}', `;
      description =
        count === 0
          ? `${defaultValueDesc}所有客户该属性都是默认值，确定要删除吗？`
          : `${defaultValueDesc}已有 ${count} 个客户被修改为 '${
              dv ? '否' : '是'
            }'，删除可能存在风险，仍要删除吗？`;
    } else {
      description =
        count === 0
          ? '所有客户该属性都是空值，确定要删除吗？'
          : `已有 ${count} 个客户的属性不为空，删除可能存在风险，仍要删除吗？`;
    }
  }

  return (
    <Modal
      title="删除客户属性"
      onOk={onRemove}
      okText="确定"
      cancelText="取消"
      onCancel={onClose}
      okDisabled={!canDelete || loading}
    >
      {loading ? (
        <Spin tip="Loading..." />
      ) : (
        <Alert type={canDelete ? 'info' : 'error'} showIcon message={description} />
      )}
    </Modal>
  );
}
