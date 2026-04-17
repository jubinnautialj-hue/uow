import React, { useContext } from 'react';
import { EditorContext } from '../TemplateEditor';
import Block from './blocks/Blocks';
import { Structure, Table, Td } from './blocks/Structures';
import './ModulePreview.less';

export default function ModulePreview({ readOnly, className }) {
  const {
    data: {
      setting: { backgroundColor, fontFamily, width },
      structures,
    },
    current,
  } = useContext(EditorContext);

  return (
    <div className={`module-preview ${className}`}>
      <div
        className="module-preview-content"
        id={readOnly ? 'module-preview-content-container' : ''}
      >
        <Table style={{ backgroundColor, align: 'center', width: '100%' }}>
          <Td style={{ fontFamily, align: 'center', width: '100%' }}>
            {(structures.length ? structures : [null]).map((structure, index) => {
              const isFocus = current.category === 'Structure' && index === current.index;

              return (
                <Block
                  key={`structure-${index}`}
                  style={{ width }}
                  readOnly={readOnly}
                  category="Structure"
                  isFocus={isFocus}
                  position={{ index }}
                  content={
                    structure && (
                      <Structure
                        widthList={structure.widthList}
                        index={index}
                        readOnly={readOnly}
                      />
                    )
                  }
                />
              );
            })}
          </Td>
        </Table>
      </div>
    </div>
  );
}
