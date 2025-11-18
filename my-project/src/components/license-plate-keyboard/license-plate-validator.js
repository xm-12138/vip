/** 
 * 车牌号码校验工具 
 * 支持：普通燃油车、新能源汽车、特殊用途车牌（挂/学/警/港/澳） 
 */ 
const LicensePlateValidator = { 
  // 省份/地区简称（含使领馆） 
  provinceCode: /[京津沪渝冀豫云辽黑湘皖鲁新苏浙赣鄂桂甘晋蒙陕吉闽贵粤青藏川宁琼使领]/, 
  // 发牌机关代号（字母，排除I、O） 
  agencyCode: /[A-HJ-NP-Z]/, 
  // 普通车牌序号（5位：数字+字母，排除I、O） 
  normalSerial: /[A-HJ-NP-Z0-9]{5}/, 
  // 新能源小型车序号（第1位为D/F，后5位为数字+字母） 
  newEnergySmallSerial: /[DF][A-HJ-NP-Z0-9]{5}/, 
  // 新能源大型车序号（前5位为数字+字母，最后1位为D/F） 
  newEnergyLargeSerial: /[A-HJ-NP-Z0-9]{5}[DF]/, 
  // 特殊用途标识（挂/学/警/港/澳，仅普通车牌最后一位可出现） 
  specialMark: /[挂学警港澳]/, 

  /** 
   * 校验普通燃油车牌（7位） 
   * 格式：省份+发牌机关+5位序号（最后一位可含特殊标识） 
   */ 
  isNormalPlate(plate) { 
    const regex = new RegExp( 
      `^${this.provinceCode.source}` + 
      `${this.agencyCode.source}` + 
      `([A-HJ-NP-Z0-9]{4}${this.specialMark.source}|${this.normalSerial.source})$` 
    ); 
    return regex.test(plate); 
  }, 

  /** 
   * 校验新能源车牌（8位） 
   * 格式：省份+发牌机关+6位序号（小型车第1位为D/F，大型车最后1位为D/F） 
   */ 
  isNewEnergyPlate(plate) { 
    const regex = new RegExp( 
      `^${this.provinceCode.source}` + 
      `${this.agencyCode.source}` + 
      `(${this.newEnergySmallSerial.source}|${this.newEnergyLargeSerial.source})$` 
    ); 
    return regex.test(plate); 
  }, 

  /** 
   * 综合校验：判断是否为有效车牌（普通+新能源） 
   */ 
  isValid(plate) { 
    if (typeof plate !== 'string') return false; 
    const trimmed = plate.trim(); 
    // 普通车牌7位，新能源8位 
    if (![7, 8].includes(trimmed.length)) return false; 
    return this.isNormalPlate(trimmed) || this.isNewEnergyPlate(trimmed); 
  } 
};

export default LicensePlateValidator;