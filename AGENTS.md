# MyDouyin

Go desktop + Android TV client (`internal/core`, `tv/android`). Verify with `go test -short . ./internal/...`.

每次合并或选择性同步上游版本时，在同一次提交中更新 `README.md` 顶部的基线徽章和「上游基线」一节。记录实际同步的上游标签、该标签对应的提交和日期，并简述本次合入内容。选择性合入时明确标注。

`README.md` 的「本仓库改动记录」只记录相对当前上游基线仍生效的本地改动。改用上游实现时，在同一次提交中移除对应条目。若只采用了部分上游实现，则改写条目，只描述剩余的本地差异。
