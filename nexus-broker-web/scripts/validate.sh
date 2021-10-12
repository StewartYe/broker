APP_HOME=/data
PID="$APP_HOME/fxdx_broker.pid"

if [ ! -f $PID ]; then
    echo "$PID not exists"
    exit -1;
fi
ps -p `cat $PID`;
r=$?
if [  ${r} -ne 0  ]; then
    echo "broker is not OK"
else
    echo "broker is OK"
fi
exit $r
