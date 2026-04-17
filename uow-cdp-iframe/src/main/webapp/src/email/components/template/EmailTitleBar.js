import React from 'react';
import BackTitleBar from '../../../floweditorV2/components/BackTitleBar';
import { createTemplate, requestVerify, updateTemplate } from '../../actions/email';
import { leaveConfirmationMessage } from './useDirty';

export async function saveData(id, data) {
  const template = {
    ...data,
    status: 'draft',
    externalId: data.externalId || Date.now() + '',
  };

  let result;
  if (id) {
    result = await updateTemplate(id, template);
  } else {
    result = await createTemplate(template);
  }

  if (result.error) {
    message.error(result.error);
    throw new Error();
  }

  await requestVerify(result.id);
  return result;
}

export default function EmailTitleBar({ template, onSave, onBack, loading, isDirty }) {
  return (
    <BackTitleBar
      backButtonProps={{
        popUp: {
          isValid: () => !isDirty(),
          onConfirm: onBack,
          placement: 'leftBottom',
          title: leaveConfirmationMessage,
        },
      }}
      actions={[
        {
          label: '保存',
          icon: 'save',
          disabled: loading || template.status === 'verifying',
          onClick: onSave,
        },
      ]}
    >
      {template.id ? '编辑' : '新建'}邮件
    </BackTitleBar>
  );
}
