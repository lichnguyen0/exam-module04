function openModal(orderId) {
    document.getElementById("orderId").value = orderId;
    document.getElementById("editModal").style.display = "block";
}

function closeModal() {
    document.getElementById("editModal").style.display = "none";
}

// Load product theo category (AJAX)
document.getElementById("categorySelect").addEventListener("change", function () {
    const categoryId = this.value;
    const productSelect = document.getElementById("productSelect");

    productSelect.innerHTML = '<option value="">-- Chọn sản phẩm --</option>';

    if (!categoryId) return;

    fetch(`/orders/products?categoryId=${categoryId}`)
        .then(res => res.json())
        .then(data => {
            data.forEach(p => {
                const option = document.createElement("option");
                option.value = p.maSp;
                option.text = p.tenSp;
                productSelect.appendChild(option);
            });
        });
});
