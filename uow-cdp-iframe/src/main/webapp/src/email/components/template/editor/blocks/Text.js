import React from 'react';
import { Table, Td } from './Structures';
import { useHTMLEditor } from './useHTMLEditor';

export function TextSetting({ setting, onChange }) {
  return null;
}

export const textProps = {
  content: '文本描述',
};

export function Text({ settingProps, onChange, ...props }) {
  const editor = useHTMLEditor({
    value: settingProps.content,
    onChange: (content) => onChange({ content }),
    ...props,
  });

  return (
    <>
      <div>
        <Table style={{ width: '100%' }}>
          <tr>
            <Td style={{ width: '100%' }}>{editor}</Td>
          </tr>
        </Table>
      </div>
    </>
  );
}
