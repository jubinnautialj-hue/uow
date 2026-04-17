import _ from 'lodash';
import React, { useContext } from 'react';
import { EditorContext } from '../../TemplateEditor';
import { contentProps, ContentSetting } from '../blocks/Contents';
import { structureProps, StructureSetting } from '../blocks/Structures';
import { GlobalSetting } from './ModuleSetting';

export function setDefinition({ category, index, col, row, data }) {
  if (category === 'Structure') {
    const structure = data.structures[index];

    if (!structure.setting) {
      structure.setting = {
        ...structureProps,
        columns: structure.widthList.map((t) => _.cloneDeep(structureProps.column)),
      };

      structure.contents = structure.widthList.map((_) => []);
    }
    data.structures[index] = structure;
  } else if (category === 'Content') {
    const content = data.structures[index].contents[col][row];
    const type = content.componentType;
    if (!content.setting) {
      content.setting = _.cloneDeep(contentProps[type]);
    }

    data.structures[index].contents[col][row] = content;
  }
}

export default function ModuleSettingIndex({ className }) {
  const { current, getSetting, setSetting, data } = useContext(EditorContext);
  const { index, col, row, category } = current;
  const setting = getSetting({ category, index, col, row });

  const props = {
    className,
    setting,
    onChange: (newSetting) => {
      setSetting({ category, index, col, row, setting: { ...setting, ...newSetting } });
    },
    globalSetting: data.setting,
  };

  if (!category) {
    return <GlobalSetting {...props} />;
  } else if (category === 'Structure') {
    return <StructureSetting {...props} />;
  } else if (category === 'Content') {
    const type = data.structures[index].contents[col][row].componentType;
    return <ContentSetting {...props} componentType={type} />;
  }
}
