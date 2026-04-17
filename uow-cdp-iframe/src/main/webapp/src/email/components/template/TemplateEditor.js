import { Row, Divider } from '@convertlab/c-design';
import React, { useEffect, useState, forwardRef, useImperativeHandle } from 'react';
import { DndProvider } from 'react-dnd';
import { HTML5Backend } from 'react-dnd-html5-backend';
import './TemplateEditor.less';
import ModulePreview from './editor/ModulePreview';
import ModuleSelector from './editor/ModuleSelector';
import ModuleSetting, { setDefinition } from './editor/settings';
import HTMLEditor, { EMAIL_EDITOR_ID } from './HTMLEditor';

export const EditorContext = React.createContext({});
const CONTAINER_ID = 'module-preview-content-container';
export default forwardRef(function TemplateEditor(
  { classPrefix, template, showDialog, rights, onChange, readOnly, setDirty, ...props },
  ref
) {
  const [data, setData] = useState(props.data);

  useImperativeHandle(ref, () => ({
    onSave() {
      if (readOnly) {
        return {
          content: document.getElementById(CONTAINER_ID).innerHTML,
          data,
        };
      } else {
        console.log('please set readOnly == true first');
      }
    },
  }));

  return (
    <Row type="flex" className="module-editor">
      <EditorContextProvider
        data={data}
        setData={(data) => {
          setData(data);
          setDirty(true);
        }}
        template={template}
        showDialog={showDialog}
        rights={rights}
      >
        <DndProvider backend={HTML5Backend}>
          <ModuleSelector className={`${classPrefix}-left`} />
          <Divider type="vertical" className="full" />
          <ModulePreview readOnly={readOnly} className={`${classPrefix}-center`} />
          <Divider type="vertical" className="full" />
        </DndProvider>
        <ModuleSetting className={`${classPrefix}-right module-editor-selector`} style={{ alignItems:'unset' }} />
      </EditorContextProvider>
    </Row>
  );
});

function EditorContextProvider({ data, setData, children, template, rights, showDialog }) {
  const [current, setCurrent] = useState({});

  function getSetting({ category, index, col, row }) {
    if (!category) {
      return data.setting;
    } else if (category === 'Structure') {
      return data.structures[index]?.setting || {};
    } else if (category === 'Content') {
      return data.structures[index]?.contents?.[col]?.[row]?.setting || {};
    }
  }

  useEffect(() => {
    const listener = document.addEventListener(
      'click',
      (e) => {
        let dom = e.target;
        let isInContent = false;
        while (dom && dom.tagName !== 'BODY') {
          if (
            dom.classList.contains('module-preview-controls') ||
            dom.classList.contains('module-setting') ||
            dom.classList.contains('cke_editable') ||
            dom.classList.contains('cke_chrome')
          ) {
            return;
          }
          if (dom.id === 'content') {
            isInContent = true;
          }
          dom = dom.parentElement;
        }
        if (isInContent) {
          setCurrent({});
        }
      },
      true
    );
    return () => document.removeEventListener('click', listener);
  }, []);

  const actionMap = {
    Structure: {
      copy(index) {
        const structureData = data.structures[index];
        actionMap.Structure.insert(index + 1, _.cloneDeep(structureData));
      },
      insert: (index, structureData) => {
        if (data.structures.length === 0) {
          data.structures[0] = structureData;
        } else {
          data.structures.splice(index, 0, structureData);
        }
        setDefinition({ category: 'Structure', index, data });
        setCurrent({ category: 'Structure', index });
      },
      move: (from, to) => {
        const index = to > from ? to - 1 : to;
        const structure = data.structures.splice(from, 1);
        data.structures.splice(index, 0, structure[0]);
        setCurrent({ category: 'Structure', index });
      },
      remove: (index) => {
        data.structures.splice(index, 1);
        setCurrent({});
      },
    },
    Content: {
      copy(index, col, row) {
        const contentData = data.structures[index].contents[col][row];
        actionMap.Content.insert(index, col, row + 1, _.cloneDeep(contentData));
      },
      insert: (sIndex, colIndex, rowIndex, contentData) => {
        const contents = data.structures[sIndex].contents[colIndex];
        if (contents.length === 0) {
          contents[0] = contentData;
        } else {
          contents.splice(rowIndex, 0, contentData);
        }

        setDefinition({
          category: 'Content',
          index: sIndex,
          row: rowIndex,
          col: colIndex,
          data,
        });
        setCurrent({ category: 'Content', index: sIndex, row: rowIndex, col: colIndex });
      },
      move: (from, to) => {
        const { index: fIndex, col: fCol, row: fRow } = from;
        const { index: tIndex, col: tCol, row: tRow } = to;

        let rowIndex = tRow;
        if (fIndex === tIndex && fCol === tCol && tRow > fRow) {
          rowIndex--;
        }

        const contentData = data.structures[fIndex].contents[fCol].splice(fRow, 1);
        data.structures[tIndex].contents[tCol].splice(rowIndex, 0, contentData[0]);

        setCurrent({ category: 'Content', index: tIndex, col: tCol, row: tRow });
      },
      remove: (sIndex, colIndex, rowIndex) => {
        const contents = data.structures[sIndex].contents[colIndex];
        contents.splice(rowIndex, 1);
        setCurrent({});
      },
    },
  };

  return (
    <EditorContext.Provider
      value={{
        setCurrent,
        current,
        data,
        rights,
        template,
        showDialog,
        getSetting,
        setSetting: ({ category, index, col, row, setting }) => {
          const currentSetting = getSetting({ category, index, col, row });
          Object.assign(currentSetting, setting);
          setData({ ...data, setting: { ...data.setting } });
        },
        actionMap,
        HtmlEditor: ({ value, onChange, ...props }) => {
          return (
            <HTMLEditor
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
              content={value}
              onChange={(content) => onChange({ content })}
            >
              <div
                {...props}
                contentEditable={true}
                name={EMAIL_EDITOR_ID}
                id={EMAIL_EDITOR_ID}
                dangerouslySetInnerHTML={{ __html: value }}
              />
            </HTMLEditor>
          );
        },
      }}
    >
      {children}
    </EditorContext.Provider>
  );
}
