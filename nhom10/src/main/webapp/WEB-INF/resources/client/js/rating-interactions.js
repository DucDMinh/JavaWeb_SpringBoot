// JavaScript for interactive star rating and thumb up functionality

$(document).ready(function() {
    const $starButtons = $('.star-rating');
    const $ratingValueInput = $('#ratingValue');
    const $ratingText = $('#ratingText');
    const $validationMessage = $('#validationMessage');
    const $validationText = $('#validationText');
    const $submitBtn = $('#submitBtn');
    const $submitSpinner = $('#submitSpinner');
    const $submitText = $('#submitText');

    function updateStarsVisual(rating) {
        $starButtons.each(function(index) {
            const starSvg = $(this).find('svg use');
            if (index < rating) {
                starSvg.attr('xlink:href', '#star-fill');
            } else {
                starSvg.attr('xlink:href', '#star-empty');
            }
        });
    }

    function hideValidationMessage() {
        if ($validationMessage.length) {
            $validationMessage.addClass('d-none').removeClass('alert-danger show');
            $validationText.text('');
        }
    }

    function showValidationMessage(text) {
        if ($validationMessage.length) {
            $validationMessage
                .removeClass('d-none')
                .addClass('alert-danger show');
            $validationText.text(text);
        }
    }

    $starButtons.on('click', function() {
        const rating = $(this).data('rating');
        $ratingValueInput.val(rating);
        $ratingText.text(`${rating}/5 sao`);
        updateStarsVisual(rating);
        hideValidationMessage();
    });

    $('#commentForm').on('submit', function(e) {
        const ratingValue = parseInt($ratingValueInput.val(), 10);
        if (isNaN(ratingValue) || ratingValue < 1) {
            e.preventDefault();
            showValidationMessage('Vui lòng chọn số sao trước khi gửi đánh giá.');
            return;
        }

        // optimistic feedback before server handles request
        $submitBtn.prop('disabled', true);
        $submitSpinner.removeClass('d-none');
        $submitText.text('Đang gửi...');
    });
});

function toggleThumbUp(button) {
    const thumbBtn = $(button);
    const thumbCountSpan = thumbBtn.find('.thumb-count');
    let currentCount = parseInt(thumbCountSpan.text(), 10);
    if (isNaN(currentCount) || currentCount < 0) {
        currentCount = 0;
    }

    if (thumbBtn.hasClass('btn-outline-secondary')) {
        thumbBtn.removeClass('btn-outline-secondary').addClass('btn-primary');
        currentCount++;
    } else {
        thumbBtn.removeClass('btn-primary').addClass('btn-outline-secondary');
        currentCount = Math.max(0, currentCount - 1);
    }

    thumbCountSpan.text(currentCount);
}