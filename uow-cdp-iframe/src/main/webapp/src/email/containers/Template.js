/**
 * Created by huangling on 26/9/2017.
 */

import { Skeleton } from 'antd';
import React, { useEffect, useState } from 'react';
import { connect } from 'react-redux';
import { getTemplate } from '../actions/email';
import TemplateWithHTML from '../components/template/TemplateWithHTML';
import TemplateWithModule from '../components/template/TemplateWithModule';
import { DIALOG_TYPE } from '../constants/index';

function Template({ params: { id, type }, router, rights, showDialog }) {
  const {
    location: { query = {} },
  } = router;

  const [template] = useTemplate({ id, type });

  if (!template) {
    return <Skeleton />;
  }

  const onBack = () => router.push('list');
  const { campaignId, campaignUuid, campaignGroup } = query;
  const campaignData = { campaignId, eventCampaignUuid: campaignUuid, groupId: campaignGroup };
  const editorProps = {
    onBack,
    campaignData,
    template,
    rights,
    showDialog,
  };
  if ((type || template.meta.editorType) === 'html') {
    return <TemplateWithHTML {...editorProps} />;
  } else {
    return <TemplateWithModule {...editorProps} />;
  }
}

const mapStateToProps = () => ({});

const mapDispatchProps = (dispatch) => ({
  showDialog: (type, args) => dispatch({ type: DIALOG_TYPE.SET_DIALOG, dialogType: type, args }),
});

export default connect(mapStateToProps, mapDispatchProps)(Template);

export function useTemplate({ id, type = 'html' }) {
  const [template, setTemplate] = useState();

  async function getTemplateData() {
    if (id) {
      const email = await getTemplate(id);
      if (!email.meta.editorType) {
        email.meta.editorType = 'html';
      }
      setTemplate(email);
    } else {
      setTemplate({
        type: 'notify',
        meta: { links: [], editorType: type },
      });
    }
  }

  useEffect(() => {
    getTemplateData();
  }, [id]);

  return [template, setTemplate];
}
