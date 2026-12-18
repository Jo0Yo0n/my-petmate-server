package io.github.jo0yo0n.mypetmate.guardian.exception;

import io.github.jo0yo0n.mypetmate.error.BusinessException;
import io.github.jo0yo0n.mypetmate.error.ErrorCode;

public class GenderChangeNotAllowedException extends BusinessException {
  public GenderChangeNotAllowedException() {
    super(ErrorCode.GENDER_CHANGE_NOT_ALLOWED, "최초 설정한 성별은 변경할 수 없습니다.");
  }
}
