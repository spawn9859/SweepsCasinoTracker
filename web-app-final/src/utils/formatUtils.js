export const parseBonus = (bonusStr) => {
    if (!bonusStr) return 0;
    const num = parseFloat(bonusStr.replace('$', '').replace(',', ''));
    return isNaN(num) ? 0 : num;
};
