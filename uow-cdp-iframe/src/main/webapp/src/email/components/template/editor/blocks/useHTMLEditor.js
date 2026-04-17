import React, { useContext, useEffect, useRef, useState } from 'react';
import HTMLEditor from '../../HTMLEditor';
import { EditorContext } from '../../TemplateEditor';
export function useHTMLEditor({ value, onChange, isFocus, readOnly, ...props }) {
  const editingContent = useRef(value);
  const { rights, showDialog, template } = useContext(EditorContext);
  const [htmlText, setHtmlText] = useState(editingContent.current || value);

  useEffect(() => {
    if (!isFocus && !readOnly && editingContent.current !== value) {
      onChange(editingContent.current);
    }
  }, [isFocus]);

  return (
    <>
      {isFocus && !readOnly && (
        <HTMLEditor
          {...props}
          content={value}
          onChange={(content) => {
            editingContent.current = content;
            setHtmlText(content);
          }}
          displayType="inline"
          toolbarGroups={[
            { name: 'undo' },
            { name: 'colors' },
            { name: 'links' },
            { name: 'basicstyles' },
            { name: 'align' },
            '/',
            { name: 'styles' },
          ]}
          showDialog={showDialog}
          rights={rights}
          name={template.name}
          links={template.meta?.links}
        />
      )}
      <div
        {...props}
        contentEditable={!readOnly}
        dangerouslySetInnerHTML={{ __html: htmlText }}
        hidden={isFocus && !readOnly}
      />
    </>
  );
}
