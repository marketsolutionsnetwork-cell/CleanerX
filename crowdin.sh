#!/bin/sh
export CROWDIN_PERSONAL_TOKEN=`cat ~/.appconfig/com.cleanerx.app/crowdin.key`
alias crowdin-cli='java -jar crowdin-cli.jar'
crowdin-cli "$@"
