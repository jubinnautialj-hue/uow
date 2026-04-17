import {
  Alert,
  Form,
  Input,
  message,
  Modal,
  Radio,
  Select,
  Typography,
} from '@convertlab/c-design';
import {
  ComputeCircle,
  computeUtil as Util,
  filter,
  FilterDeptsAlert,
  service,
} from '@convertlab/ui-common';
import React, { useEffect, useRef, useState } from 'react';
import CampaignSelector from '../../email/components/template/CampaignSelector';

const { Text } = Typography;
const ListService = service.meta.list;
const EventLineFilters = filter.EventLineFilters;
const RadioGroup = Radio.Group;
const RadioButton = Radio.Button;
const FormItem = Form.Item;

const { TextArea } = Input;
const NameReg = /^[^!\@\$#%^&*+|\\{}\[\]:;?<>`\'\"\=,/]+$/;

const GROUP_TYPE = {
  STATIC_SINGLE: 'static_single',
  STATIC_BATCH: 'static_batch',
  SYSTEM: 'system',
};

export default function GroupEditor({
  onClose,
  onSave,
  id,
  isStatic,
  intervalType,
  intervalValue,
  disableQueryOptimization,
  filters,
  campaignData,
  ...props
}) {
  const defaultType = isStatic === false ? GROUP_TYPE.SYSTEM : GROUP_TYPE.STATIC_SINGLE;
  const [name, setName] = useState(props.name);
  const [type, setType] = useState(defaultType);
  const [isManualCalc, setIsManualCalc] = useState(!intervalType || intervalType === 'manual');
  const [staticType, setStaticType] = useState(defaultType);
  const [description, setDescription] = useState(props.description);
  const [dupDataList, setDupDataList] = useState([]);
  const [batchGroup, setBatchGroup] = useState([]);
  const filter = useRef();
  const circle = useRef();
  const campaignSelector = useRef();
  const circleValue = Util.contaryDealCircles(intervalType, intervalValue);

  useEffect(() => {
    setDupDataList([]);
  }, [batchGroup]);

  async function createSingleStatic() {
    let result;
    let typeDesc;
    if (id) {
      typeDesc = '修改';
      result = await ListService.update(id, { name, description });
    } else {
      typeDesc = '创建';
      result = await ListService.create({
        name,
        isStatic: true,
        folderId: '',
        description,
      });
    }

    if (result.error) {
      message.error(typeDesc + '失败,' + result.error.message);
    } else {
      afterSave([result.id], '群组创建成功！');
    }
  }

  async function afterSave(ids, successMsg) {
    onSave(ids);

    const promiseList = ids.map((id) => campaignSelector.current.saveCampaign(id));
    const campaignSaved = await Promise.all(promiseList);
    if (campaignSaved.every((saved) => saved)) {
      message.success('成功创建群组并且成功关联营销活动...');
    } else {
      message.success(successMsg);
    }
  }

  async function createBatchStatic() {
    if (batchGroup.length > 20) {
      message.error('群组不能超过20个！');
      return;
    }

    const groupNameMap = {};
    const dupDataList = [];
    for (const name of batchGroup) {
      if (!name.trim()) {
        message.error('有群组名称为空！');
        return;
      }

      if (Util.getCharLength(name) > 60) {
        message.error('有群组长度超过60个字符！');
        return;
      }

      if (!groupNameMap[name]) {
        groupNameMap[name] = true;
      } else {
        dupDataList.push(name);
      }
    }

    if (dupDataList.length > 0) {
      setDupDataList(dupDataList);
      return;
    }

    const { success, list } = await ListService.batchCheckName(
      batchGroup.reduce((gMap, name, i) => ({ ...gMap, [i]: name }))
    );

    if (success) {
      const data = batchGroup.map((name) => ({ name, description: '', folderId: '' }));
      const { status, ids } = await ListService.batchAddStaticGroup(data);

      if (status == 'success') {
        afterSave(ids, '批量创建成功！');
      }
    } else {
      setDupDataList(list);
    }
  }

  async function createSystemGroup() {
    const filters = filter.current.onConfirm();

    if (!filters) {
      return;
    }

    const data = {
      name: name,
      isStatic: false,
      rows: 20,
      description,
      intervalType: 'manual',
      intervalDescription: '手动',
      filters,
    };

    if (!isManualCalc) {
      const circles = circle.current.onConfirm();

      if (circles.num < 1) {
        return;
      }

      const { intervalType, intervalValue } = Util.dealCircles(circles);
      data.intervalType = intervalType;
      data.intervalValue = intervalValue;
      data.intervalDescription = circles.startStepName[0];
    }

    let typeDesc = '';
    let result, successMsg;
    try {
      if (!id) {
        result = await ListService.create(data);
        typeDesc = '创建';
        successMsg = '成功。群组的创建可能需要一段时间才能在界面显示出来,请耐心等待...';
      } else {
        result = await ListService.update(id, data);
        typeDesc = '修改';
        successMsg = '成功。群组的变更可能需要一段时间才能在界面显示出来,请耐心等待...';
      }

      if (result.error) {
        message.error(typeDesc + '失败,' + result.error.message);
        return;
      }
    } catch (e) {
      message.error('Sorry, 保存失败,请联系管理员。');
      return;
    }

    afterSave([result.id], typeDesc + successMsg);
  }

  async function onOk() {
    if (staticType == GROUP_TYPE.STATIC_BATCH) {
      await createBatchStatic();
    } else {
      if (!name) {
        message.error('请输入群组名称！');
        return;
      } else if (!NameReg.test(name)) {
        message.error('群组名称存在特殊符号');
        return;
      }
      if (Util.getCharLength(name) > 60) {
        message.error('群组名称超过60个字符！');
        return;
      }
      if (Util.getCharLength(description) > 300) {
        message.error('群组描述超过300个字符！');
        return;
      }

      if (!id || name !== props.name) {
        const { success } = await ListService.checkName(name);
        if (!success) {
          message.error('该群组名称已存在');
          return;
        }
      }

      if (type === GROUP_TYPE.SYSTEM) {
        await createSystemGroup();
      } else {
        await createSingleStatic();
      }
    }
  }

  return (
    <Modal visible title={`${id ? '编辑' : '添加'}群组`} onOk={onOk} onCancel={onClose} width={900}>
      <Form labelCol={{ span: 3 }} wrapperCol={{ span: 20 }}>
        {!id && isStatic == null && (
          <FormItem
            label="群组类型"
            required
            labelLineHeight="35px"
            help={
              type === GROUP_TYPE.SYSTEM
                ? '点击确定按钮后会将满足规则的客户加入群组，之后将根据重算方式进行重算'
                : '无圈群规则，可自由将客户加入或移出该群组'
            }
          >
            <RadioGroup onChange={(e) => setType(e.target.value)} value={type}>
              <RadioButton value={GROUP_TYPE.STATIC_SINGLE}>静态群组</RadioButton>
              <RadioButton value={GROUP_TYPE.SYSTEM}>智能群组</RadioButton>
            </RadioGroup>
          </FormItem>
        )}
        {type !== GROUP_TYPE.SYSTEM && !id && (
          <FormItem label="创建方式" required>
            <RadioGroup onChange={(e) => setStaticType(e.target.value)} value={staticType}>
              <Radio value={GROUP_TYPE.STATIC_SINGLE}>单个创建</Radio>
              <Radio value={GROUP_TYPE.STATIC_BATCH}>批量创建</Radio>
            </RadioGroup>
          </FormItem>
        )}
        {type === GROUP_TYPE.STATIC_SINGLE && staticType === GROUP_TYPE.STATIC_BATCH ? (
          <FormItem label="群组名称" required className="cl-form-item-first-line-input">
            <Select
              className="-line"
              mode="tags"
              value={batchGroup}
              placeholder="输入群组名称并回车。至多填写20个"
              onChange={(g) => g && setBatchGroup(g)}
            />
            <Text type="secondary">共{batchGroup.length}个</Text>
            {!!dupDataList.length && (
              <Alert
                type="error"
                message="以下群组中存在同名群组（或在系统中已有同名群组）"
                description={dupDataList.join(', ')}
              />
            )}
          </FormItem>
        ) : (
          <>
            <FormItem label="群组名称" required>
              <Input value={name} maxLength={60} onChange={(e) => setName(e.target.value)} />
            </FormItem>
            <FormItem label="群组描述">
              <TextArea
                maxLength={300}
                value={description}
                onChange={(e) => setDescription(e.target.value)}
                rows={4}
              />
            </FormItem>
          </>
        )}
        <FormItem label="关联营销活动" className="cl-form-item-first-line-input">
          <CampaignSelector
            {...campaignData}
            contentId={id}
            contentType="list"
            ref={campaignSelector}
          />
        </FormItem>
        {type === GROUP_TYPE.SYSTEM && (
          <>
            <FormItem
              label="计算周期"
              required
              labelLineHeight="35px"
              help={
                isManualCalc
                  ? '不会定期重算，之后要获取满足规则的客户，需要手动点击重新计算'
                  : '根据下面设定的周期，群组会重新计算满足规则的客户'
              }
            >
              <RadioGroup value={isManualCalc} onChange={(e) => setIsManualCalc(e.target.value)}>
                <RadioButton value={true}>手动重算</RadioButton>
                <RadioButton value={false}>定期重算</RadioButton>
              </RadioGroup>
            </FormItem>

            {!isManualCalc && (
              <FormItem label=" ">
                <ComputeCircle
                  circleValue={circleValue}
                  titleSpan={4}
                  ref={circle}
                  limitType="list"
                  createMode={!id}
                />
              </FormItem>
            )}

            <FormItem label="群组规则" required>
              <FilterDeptsAlert
                resourceType={'list'}
                resourceCode={id}
                type={id ? 'edit' : 'create'}
              />
              <EventLineFilters filters={filters} ref={filter}/>
            </FormItem>
          </>
        )}
      </Form>
    </Modal>
  );
}
