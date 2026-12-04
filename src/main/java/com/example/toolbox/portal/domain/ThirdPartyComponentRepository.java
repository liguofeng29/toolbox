package com.example.toolbox.portal.domain;

/** サードパーティのソフトウェアの一覧の取得元。 */
public interface ThirdPartyComponentRepository {

  ThirdPartyComponents findAll();
}
