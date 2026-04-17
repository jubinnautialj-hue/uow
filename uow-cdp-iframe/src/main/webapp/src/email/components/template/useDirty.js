import { useEffect, useState } from 'react';

export const leaveConfirmationMessage =
  '您的编辑尚未保存，跳转页面将失去您的编辑结果，您确定要离开吗？';

export function useDirty({ checkDirty }) {
  const [dirty, setDirty] = useState(false);
  function beforeUnload(e) {
    if (checkDirty()) {
      (e || window.event).returnValue = leaveConfirmationMessage;
      return leaveConfirmationMessage;
    }
  }

  useEffect(() => {
    window.addEventListener('beforeunload', beforeUnload);

    return () => {
      window.removeEventListener('beforeunload', beforeUnload);
    };
  }, [dirty]);

  return [dirty, setDirty];
}
