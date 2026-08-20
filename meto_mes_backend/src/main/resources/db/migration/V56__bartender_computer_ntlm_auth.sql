ALTER TABLE `mo_bartender_computer`
  ADD COLUMN `domain` VARCHAR(64) NOT NULL DEFAULT '' COMMENT 'NTLM 域，本机账号填计算机名' AFTER `port`,
  ADD COLUMN `username` VARCHAR(64) NOT NULL DEFAULT '' COMMENT 'Windows 账号' AFTER `domain`,
  ADD COLUMN `password` VARCHAR(128) NOT NULL DEFAULT '' COMMENT 'Windows 密码' AFTER `username`;
