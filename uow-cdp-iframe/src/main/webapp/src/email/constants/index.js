/**
 * Created by huangling on 5/7/2017.
 */
import SendingDialog from '../components/SendingDialog';
import { dialog } from '@convertlab/ui-common';
const InsertVariableDialog = dialog.InsertVariableDialog;
const SelectImageDialog = dialog.SelectImageDialog;
const EquityDialog = dialog.EquityDialog;
import { META_TYPE, PAGE_TYPE } from '../../pagev2/constants/index';
export * from './utils';
const TrackingDialog = dialog.TrackingDialog;

export const SET_AVAILABLE = 'SET_AVAILABLE';
export const SET_QUOTA = 'SET_QUOTA';
export const SET_APPLIED = 'SET_APPLIED';
export const SET_PREVIEW = 'SET_PREVIEW';

const DIALOG_TYPE = {
  SET_DIALOG: 'SET_DIALOG',
  TRACKING: 'TrackingDialog',
  CUSTOMER_PROPS: 'InsertVariableDialog',
  SENDING: 'SendingDialog',
  DEFAULT: 'DEFAULT_DIALOG',
  EQUITY: 'EquityDialog',
  SELECT_IMAGE_DIALOG: 'SelectImageDialog',
};

const CHANNELS_MAP = {};

const Dialogs = {
  SendingDialog,
  InsertVariableDialog: InsertVariableDialog,
  TrackingDialog: TrackingDialog,
  EquityDialog: EquityDialog,
  SelectImageDialog: SelectImageDialog,
};

const RegExps = {
  shortLinkString: `\\$\\{surl!"([^}]*?)"}`,
  promoCodeString: `\\$\\{promoCode@(\\d+)?.*?"(.*?)"\\}`,
  // ${xxx@0!""}
  notShortLinkString: `\\$\\{([^s][^@}]+?)@(\\d+)!"([^}]*?)"\\}`,
  shortLink: new RegExp(`\\$\\{surl!"([^}]*?)"}`),
  promoCode: new RegExp(`\\$\\{promoCode@(\\d+)?.*?"(.*?)"\\}`),
  notShortLink: new RegExp(`\\$\\{([^@!}]+?)(@(\\d+))?!"([^}]*?)"\\}`, 'g'),
};

const MENUS = [
  {
    key: 'list',
    text: '邮件列表',
    icon: 'cl:fasongliebiao',
  },
  {
    key: 'schedule',
    text: '计划中的定时群发',
    icon: 'cl:dingshifasong',
  },
  {
    key: 'sendRecords',
    text: '群发记录',
    icon: 'cl:qunfajilu',
  },
  {
    key: 'settings',
    text: '域名设置',
    icon: 'cl:yumingshezhi',
  },
  {
    key: 'management',
    text: '问题邮箱管理',
    icon: 'cl:wentiyoujian',
  },
];

export { DIALOG_TYPE, Dialogs, RegExps, CHANNELS_MAP, META_TYPE, PAGE_TYPE, MENUS };
