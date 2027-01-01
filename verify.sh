#!/bin/sh
set -eu
cd "$(dirname "$0")"
./run.sh test
java -cp out Regression
result=$(printf '%s\n' 1 user abc12345 2 user abc12345 7 999 10 999 4 X 7 1 test low - 10 1 1 9 1 11 1 n 8 1 0 | java -Dfile.encoding=UTF-8 -cp out todo.Main)
[ "$(printf '%s' "$result" | grep -c 'مورد یافت نشد')" -eq 2 ]
printf '%s' "$result" | grep -q 'قابل ویرایش نیست'
printf '%s' "$result" | grep -q 'حذف لغو شد'
[ "$(printf '%s' "$result" | grep -c 'test | کم | بدون مهلت | انجام‌شده')" -eq 2 ]
echo "CLI regression PASS"
