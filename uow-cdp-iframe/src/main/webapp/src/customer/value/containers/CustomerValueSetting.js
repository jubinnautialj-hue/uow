import { MainMenu } from '@convertlab/ui-common';
import React from 'react';
import { withRouter } from 'react-router';
import ScoringSetting from '../components/ScoringSetting';
import ScoringSettingItemEdit from '../components/ScoringSettingItemEdit';
import ScoringSettingRecordList from '../components/ScoringSettingRecordList';
import { connectComponent } from '../store/reduxUtility';
import { Layout } from '@convertlab/c-design';

class CustomerValueSetting extends React.Component {
  constructor(props) {
    super(props);

    this.ping = null;
    props.fetchUserInfo();
    props.getCustomerScoreRuleList();
  }

  render() {
    const { scoringSettingItem } = this.props;

    return (
      <Layout>
        <Layout.Header>
          <MainMenu />
        </Layout.Header>
        <Layout>
          <Layout.Sider width="300px" slideable={false}>
            <ScoringSettingRecordList {...this.props} />
          </Layout.Sider>
          <Layout.Content>
            <ScoringSetting {...this.props} />
            {scoringSettingItem && <ScoringSettingItemEdit />}
          </Layout.Content>
        </Layout>
      </Layout>
    );
  }
}

export default connectComponent({
  component: withRouter(CustomerValueSetting),
  stateProps: [
    'customerScoreRule',
    'scoringSettingRecord',
    'rights',
    'scoringSettingDraftRecord',
    'scoringSettingRecordID',
    'scoringSettingItem',
  ],
  actionProps: [
    'getCustomerScoreRuleList',

    'fetchScoringSettingRecord',
    'saveScoringSettingRecord',

    'fetchUserInfo',

    'addScoringSettingRecord',
    'copyScoringSettingRecord',
    'selectScoringSettingRecord',
    'selectScoringSettingRecordID',
    'deleteScoringSettingRecord',
    'fetchOriginScoringSettingRecord',

    'changeShowType',
    'changeFactor',
    'toggleShowMore',
    'selectScoringSettingItem',
  ],
});
