/**
 * Created by huangling on 05/04/2017.
 */
import AddCustomerDialog from './AddCustomerDialog';
import EditDescriptionDialog from './EditDescriptionDialog';
import EditNameDialog from './EditNameDialog';
import ExportDialog from './ExportDialog';
import MoveDialog from './MoveDialog';
import TargetGroupEditor from './TargetGroupEditor';

const DIALOG = {
  RENAME: 'RENAME',
  GROUP_EDITOR: 'GROUP_EDITOR',
  EXPORT_CSV: 'EXPORT_CSV',
  EXPORT_OPEN_ID: 'EXPORT_OPEN_ID',
  BATCH_DEL_CUSTOMER: 'BATCH_DEL_CUSTOMER',
  MOVE_OUT: 'MOVE_OUT',
  COPY_LIST: 'COPY_LIST',
  ADD_CUSTOMER: 'ADD_CUSTOMER',
  TagEditDialogContent: 'TagEditDialogContent',
  REDESCRIPTION: 'REDESCRIPTION',
};

export {
  EditNameDialog,
  ExportDialog,
  TargetGroupEditor,
  MoveDialog,
  AddCustomerDialog,
  EditDescriptionDialog,
  DIALOG,
};
