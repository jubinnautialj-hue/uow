/**
 * Created by huangling on 8/11/2018.
 */

import React, { useState, useEffect } from 'react';
import {
  Row,
  Checkbox,
  Spin,
  Pagination,
  Input,
  Card,
  Col,
  Button,
  Divider,
  Popconfirm,
  Typography,
  Layout,
} from '@convertlab/c-design';
import BatchMergeDialog from './BatchMergeDialog';
import MergeGroup from './MergeGroup';

import { MERGE_DESC } from './index';
const Search = Input.Search;
const { Text, Paragraph } = Typography;

export default function (props) {
  const {
    loading,
    mergeGroups,
    metaMap,
    pubAccountMap,
    identityDefMap,
    isBatchRunning,
    readOnly,
    pagination: { current, total, searchTotal, pageSize },
    categoryMap,
    categoryId,
    onFinishMerge,
    onMerge,
    mergeType,
    onBack,
    onFinishTask,
    queryTaskCategory,
  } = props;

  const [query, setQuery] = useState('');
  const [showDialog, setShowDialog] = useState(false);

  useEffect(() => {
    if (!loading) {
      onMerge({
        current,
        query,
        needTotal: !!query,
      });
    }
  }, [query, loading]);

  if (loading) {
    return <Spin size="large" />;
  }

  const category = categoryMap[categoryId] || {};
  const { leftGroupCount = 0, leftCustomerCount = 0 } = category;

  return (
    <Layout.Content className="cl-customer-merge-progress">
      <Card>
        <Row type="flex" justify="space-between" align="middle">
          <Text>
            <Text>
              {readOnly ? '查看' : '合并'}
              {MERGE_DESC[mergeType]}相同客户 剩余待合并：
            </Text>
            <Text type="warning">{leftGroupCount}</Text> 分组,
            <Text type="warning">{leftCustomerCount}</Text> 客户
          </Text>
          {category && (
            <Col>
              {category.type === 'recommended' && (
                <>
                  <Button icon="cl:shoudong" onClick={() => setShowDialog(true)} type="link">
                    批量合并
                  </Button>
                  <Divider type="vertical" />
                </>
              )}
              <Button icon="rollback" onClick={onBack} type="link">
                返回
              </Button>
              <Divider type="vertical" />
              <Popconfirm title="确定要结束本次合并吗?" onConfirm={onFinishTask}>
                <Button icon="stop" danger type="link">
                  结束本次合并
                </Button>
              </Popconfirm>
            </Col>
          )}
        </Row>
        <Divider />
        <Row type="flex" justify="space-between" align="middle">
          {!readOnly && (
            <Row>
              通过"{<Checkbox checked={false} />}
              "选择需要合并的客户,直接点击属性值,可选择作为合并后的保留内容
            </Row>
          )}
          <Row>
            <Search placeholder={`输入${MERGE_DESC[mergeType]}查询`} onSearch={setQuery} />
          </Row>
        </Row>
      </Card>
      {mergeGroups.slice(0, 5).map((group, i) => {
        return (
          <MergeGroup
            key={i}
            readOnly={readOnly}
            group={group}
            metaMap={metaMap}
            onFinish={() => onFinishMerge(group.id)}
            pubAccountMap={pubAccountMap}
            identityDefMap={identityDefMap}
          />
        );
      })}
      <Pagination
        current={current}
        pageSize={pageSize}
        total={query ? searchTotal : total}
        onChange={(current) => onMerge({ current })}
        showTotal={(total, range) => `共${total}组客户, 第${range[0]}-${range[1]}组`}
      />
      {showDialog && (
        <BatchMergeDialog
          leftGroupCount={leftGroupCount}
          leftCustomerCount={leftCustomerCount}
          processing={isBatchRunning}
          onClose={(processing) => {
            setShowDialog(false);

            if (processing) {
              queryTaskCategory();
            }
          }}
          id={categoryId}
        />
      )}
    </Layout.Content>
  );
}
