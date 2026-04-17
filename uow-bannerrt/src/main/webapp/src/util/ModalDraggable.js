import $ from 'jquery';

export default function makeModalDraggable() {
    if (window.modalDraggable) return;
    window.modalDraggable = true;

    $('body')
        .on('mousedown', '.ant-modal-title', function (e) {
            $(this).data('pos', {x: e.originalEvent.screenX, y: e.originalEvent.screenY});
            $(this).data('modal-pos', {
                x: parseInt($(this).parents('.ant-modal').css('margin-left')),
                y: parseInt($(this).parents('.ant-modal').css('margin-top'))
            });
            window.currentModal = $(this).parents('.ant-modal');
        })
        .on('mousemove', function (e) {
            if (e.buttons < 1) return;
            if (!window.currentModal) return;
            let $modal = window.currentModal.find('.ant-modal-title');
            let original = $modal.data('pos');
            let modalPos = $modal.data('modal-pos');
            let step = {
                x: original.x - e.originalEvent.screenX,
                y: original.y - e.originalEvent.screenY
            };
            $modal.parents('.ant-modal')
                .css({
                    'margin-top': modalPos.y - step.y,
                    'margin-left': modalPos.x - step.x
                });
            e.stopPropagation();
            return false;
        })
        .on('mouseup', function () {
            window.currentModal = false;
        });
}